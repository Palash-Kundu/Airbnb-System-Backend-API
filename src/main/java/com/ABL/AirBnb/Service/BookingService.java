package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.DTO.BookingDto;
import com.ABL.AirBnb.DTO.BookingRequestDto;
import com.ABL.AirBnb.DTO.GuestDto;
import com.ABL.AirBnb.DTO.HotelBookingReportDto;
import com.ABL.AirBnb.Entity.*;
import com.ABL.AirBnb.Entity.Booking;
import com.ABL.AirBnb.Entity.Auth.User;
import com.ABL.AirBnb.Entity.Enums.BookingStatus;
import com.ABL.AirBnb.Exceptions.ResourceNotFoundException;
import com.ABL.AirBnb.Exceptions.StateMismatchException;
import com.ABL.AirBnb.Exceptions.UnauthorizedDeniedAccessException;
import com.ABL.AirBnb.Repository.*;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import static com.ABL.AirBnb.Utility.UtilClasses.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService implements IBookingService{
    private final InventoryRepository inventoryRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final GuestRepository guestRepository;
    private final ModelMapper modelMapper;
    private final CheckoutService checkoutService;
    private final PriceUpdateService priceUpdateService;
    @Value("${frontend_url}")
    String frontEndUrl;
    @Override
    @Transactional
    public BookingDto initiateBooking(BookingRequestDto bookingRequestDto) {
        log.info("Fetching the hotel with id : "+bookingRequestDto.getHotelId());
        Hotel hotel = this.hotelRepository.findById(bookingRequestDto.getHotelId()).orElseThrow(()->
                new ResourceNotFoundException("No hotel found with id : "+bookingRequestDto.getHotelId()));
        log.info("Fetching the room with id : "+bookingRequestDto.getRoomId());
        Room room = this.roomRepository.findById(bookingRequestDto.getRoomId()).orElseThrow(()->
                new ResourceNotFoundException("No room found with id : "+bookingRequestDto.getRoomId()));
        log.info("Fetching the inventory for hotel id : "+bookingRequestDto.getHotelId()+
                " room id : "+bookingRequestDto.getRoomId() +
                " checkin date : "+bookingRequestDto.getCheckinDate()+
                " checkout date : "+bookingRequestDto.getCheckoutDate());
        List<Inventory> inventoryList = this.inventoryRepository.findAvailableInventoriesAndLock(bookingRequestDto.getHotelId(),
                                                                                                bookingRequestDto.getRoomId(),
                                                                                                bookingRequestDto.getCheckinDate(),
                                                                                                bookingRequestDto.getCheckoutDate(),
                                                                                                bookingRequestDto.getRoomCount());

        Long dayCount = ChronoUnit.DAYS.between(bookingRequestDto.getCheckinDate(),bookingRequestDto.getCheckoutDate()) + 1;
        if(inventoryList.size() != dayCount){
            throw new ResourceNotFoundException("Room is not available");
        }
        //When initiating booking mark the rooms as reserved so increase the reservedCount
        for(Inventory inventory : inventoryList){
            inventory.setReservedCount(bookingRequestDto.getRoomCount());
            //inventory.setBookedCount(inventory.getBookedCount() + bookingRequestDto.getRoomCount());
        }
        inventoryRepository.saveAll(inventoryList);

        BigDecimal totalPrice = this.priceUpdateService.calculateTotalPriceOfBooking(inventoryList);
        totalPrice = totalPrice.multiply(BigDecimal.valueOf(bookingRequestDto.getRoomCount()));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Booking booking = Booking.builder().bookingId(null)
                .checkinDate(bookingRequestDto.getCheckinDate())
                .checkoutDate(bookingRequestDto.getCheckoutDate())
                .room(room)
                .hotel(hotel)
                .user(user)
                .guest(null)
                .status(BookingStatus.RESERVED)
                .roomCount(bookingRequestDto.getRoomCount())
                .amount(totalPrice)
                .build();
        Booking initiatedBookingRecord = this.bookingRepository.save(booking);
        return this.modelMapper.map(initiatedBookingRecord,BookingDto.class);
    }

    @Override
    @Transactional
    public BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList) {
        log.info("Fetching booking details with id : "+bookingId);
        Booking booking = this.bookingRepository.findById(bookingId).orElseThrow(()->
                new ResourceNotFoundException("No booking details found with id : "+bookingId));
        log.info("Checking booking is expired or not");
        if(isBookingExpired(booking)){
            throw new StateMismatchException("Booking time exceeded");
        }
        if(booking.getStatus() != BookingStatus.RESERVED){
            throw new StateMismatchException("Booking expired");
        }
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!booking.getUser().equals(user)){
            throw new UnauthorizedDeniedAccessException("Booking ownership does not lie with user with id "+user.getId());
        }
        log.info("Adding Guests in the Booking with id : "+bookingId);
        List<Guest> guestList = guestDtoList.stream().
                                map(guestDto -> this.modelMapper.map(guestDto,Guest.class))
                                .collect(Collectors.toList());
        for(Guest guest: guestList){
            guest.setUser(user);
            guest = this.guestRepository.save(guest);
            booking.getGuest().add(guest);
        }
        log.info("Guests added");
        booking.setStatus(BookingStatus.GUEST_ADDED);
        booking = this.bookingRepository.save(booking);
        return this.modelMapper.map(booking,BookingDto.class);
    }

    @Override
    @Transactional
    public String initiatePayment(Long bookingId) {
        log.info("Fetching booking details with id : "+bookingId);
        Booking booking = this.bookingRepository.findById(bookingId).orElseThrow(()->
                new ResourceNotFoundException("No booking found with id : "+bookingId));
        if(this.isBookingExpired(booking)){
            throw new StateMismatchException("Booking timed out");
        }
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        log.info("User Fetched : "+user.getEmail());
        if(!user.equals(booking.getUser())){
            throw new UnauthorizedDeniedAccessException("Booking ownership does not lie with user with id : "+user.getId());
        }
        log.info("Calling checkout session");
        String sessionUrl = this.checkoutService.getCheckoutSession(booking,
                                                                    frontEndUrl+"/successUrl",
                                                                    frontEndUrl+"/failureUrl");
        booking.setStatus(BookingStatus.PAYMENT_PENDING);
        this.bookingRepository.save(booking);
        return sessionUrl;
    }

    @Override
    @Transactional
    public void capturePayment(Event event) {
        if(event.getType().equals("checkout.session.completed")){
            Session session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);
            if (session == null) throw new ResourceNotFoundException("Invalid session");
            else{
                String sessionId = session.getId();
                Booking booking = this.bookingRepository.findByPaymentSessionId(sessionId).orElseThrow(
                        ()-> new ResourceNotFoundException("No booking found with session id : "+sessionId));
                booking.setStatus(BookingStatus.CONFIRMED);
                this.bookingRepository.save(booking);

                this.inventoryRepository.findAndLockReservedInventories(booking.getHotel().getId(), booking.getRoom().getId()
                        , booking.getCheckinDate(), booking.getCheckoutDate(), booking.getRoomCount());

                Integer updateCount = this.inventoryRepository.confirmBooking(booking.getHotel().getId(),booking.getRoom().getId(),
                        booking.getCheckinDate(),booking.getCheckoutDate(), booking.getRoomCount());
                if(updateCount == 0){
                    new StateMismatchException("Booking cannot be confirmed");
                }
                else{
                    log.info("Booking Confirmed Successfully !!");
                }
            }
        }
        else{
            log.warn("Event Not handled {} \n",event.getType());
        }
    }

    @Override
    public List<BookingDto> getBookingsByHotel(Long hotelId) {
        Hotel hotel = this.hotelRepository.findById(hotelId).orElseThrow(()->
                new ResourceNotFoundException("Hotel not found with id : "+hotelId));
        log.info("Hotel Fetched : {}",hotel.getOwner().getId());
        log.info("!getCurrentUser().equals(hotel.getOwner())"+(getCurrentUser().getId()));
        log.info("!getCurrentUser().equals(hotel.getOwner())"+!getCurrentUser().equals(hotel.getOwner()));
        if(!hotel.getOwner().equals(getCurrentUser())) throw new AccessDeniedException("Hotel ownership does not lie with current user");
        log.info("Checking for bookings");
        List<Booking> bookingList = this.bookingRepository.findByHotel(hotel).orElseThrow(()->
                new ResourceNotFoundException("No booking found"));
        return bookingList.stream()
                .map(booking -> this.modelMapper.map(booking,BookingDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public HotelBookingReportDto generateBookingReport(Long hotelId, LocalDateTime startDate, LocalDateTime endDate) {
        Hotel hotel = this.hotelRepository.findById(hotelId).orElseThrow(
                ()-> new ResourceNotFoundException("No Hotel found with id : "+hotelId));
        if(!hotel.getOwner().equals(getCurrentUser())) throw  new AccessDeniedException("Hotel Ownership does not lie with current user");
        List<Booking> bookingList = this.bookingRepository.findByHotelAndCreatedOnBetween(hotel,startDate,endDate);
        if(bookingList.isEmpty()) throw new ResourceNotFoundException("No booking found for given date range");
        Long totalConfirmedBookingCount = bookingList.stream().filter(booking ->
                                                            booking.getStatus() == BookingStatus.CONFIRMED)
                                                            .count();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        for(Booking booking : bookingList){
            if(booking.getStatus() == BookingStatus.CONFIRMED){
                totalRevenue = totalRevenue.add(booking.getAmount());
            }
        }
        BigDecimal averageRevenue = totalRevenue == BigDecimal.ZERO ? BigDecimal.ZERO :totalRevenue.divide(BigDecimal.valueOf(totalConfirmedBookingCount));
        HotelBookingReportDto hotelBookingReportDto = HotelBookingReportDto.builder()
                                        .bookingCount(totalConfirmedBookingCount)
                                        .totalRevenue(totalRevenue)
                                        .averagePrice(averageRevenue)
                                        .build();
        return hotelBookingReportDto;
    }

    public Boolean isBookingExpired(Booking booking){
        return booking.getCreatedOn().plusMinutes(15).isBefore(LocalDateTime.now());
    }
    @Transactional
    public Boolean cancelBooking(Long bookingId){
        Booking booking = this.bookingRepository.findById(bookingId).orElseThrow(()->
                new ResourceNotFoundException("No booking details found with id : "+bookingId));
        log.info("Checking booking is expired or not");
        if(booking.getStatus() != BookingStatus.CONFIRMED){
            throw new StateMismatchException("Booking expired");
        }
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!booking.getUser().equals(user)){
            throw new UnauthorizedDeniedAccessException("Booking ownership does not lie with user with id "+user.getId());
        }
        booking.setStatus(BookingStatus.EXPIRED);
        this.bookingRepository.save(booking);
        this.inventoryRepository.findAndLockReservedInventories(booking.getHotel().getId(), booking.getRoom().getId()
                , booking.getCheckinDate(), booking.getCheckoutDate(), booking.getRoomCount());

        Integer updateCount = this.inventoryRepository.cancelBooking(booking.getHotel().getId(),booking.getRoom().getId(),
                booking.getCheckinDate(),booking.getCheckoutDate(), booking.getRoomCount());
        if(updateCount == 0){
            new StateMismatchException("Booking cannot be confirmed");
        }
        else{
            log.info("Booking Cancelled Successfully !!");
        }
        try {
            Session session = Session.retrieve(booking.getPaymentSessionId());
            RefundCreateParams refundCreateParams = RefundCreateParams.builder()
                    .setPaymentIntent(session.getPaymentIntent())
                    .build();
            Refund.create(refundCreateParams);
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
        return true;
    }
}
