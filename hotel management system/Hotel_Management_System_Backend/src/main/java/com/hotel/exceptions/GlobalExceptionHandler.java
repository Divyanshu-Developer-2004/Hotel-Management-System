package com.hotel.exceptions;

import java.time.format.DateTimeParseException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.hotel.exceptions.payment.EmptyDbNoDataException;
import com.hotel.exceptions.payment.InvalidAmountException;
import com.hotel.exceptions.payment.PaymentNotFoundException;
import com.hotel.exceptions.payment.InvalidDateReangeException;
import com.hotel.exceptions.payment.InvalidInputException;
import com.hotel.exceptions.review.InvalidRatingException;
import com.hotel.exceptions.review.InvalidReservationIdException;
import com.hotel.exceptions.review.NoReviewDataException;
import com.hotel.exceptions.hotelservice.DuplicateHotelException;
import com.hotel.exceptions.hotelservice.HotelNotFoundException;
import com.hotel.exceptions.hotelservice.HotelUpdateFailedException;
import com.hotel.exceptions.hotelservice.NoHotelsFoundException;
import com.hotel.exceptions.reservation.InvalidPhoneNumberException;
import com.hotel.exceptions.reservation.InvalidReservationDateOrderException;
import com.hotel.exceptions.reservation.NoReservationsFoundException;
import com.hotel.exceptions.reservation.ReservationNotFoundException;
import com.hotel.exceptions.reservation.RoomIdRequiredException;
import com.hotel.exceptions.reservation.RoomNotAvailableException;
import com.hotel.exceptions.reservation.RoomNotFoundException;
import com.hotel.exceptions.roomtype.DuplicateRoomTypeException;
import com.hotel.exceptions.roomtype.InvalidOccupancyException;
import com.hotel.exceptions.roomtype.InvalidPriceException;
import com.hotel.exceptions.roomtype.InvalidRoomTypeIdException;
import com.hotel.exceptions.roomtype.NoRoomTypesFoundException;
import com.hotel.exceptions.roomtype.RoomTypeNotFoundException;
import com.hotel.exceptions.reservation.NoUpcomingReservationsFoundException;
import com.hotel.exceptions.amenity.AmenityAlreadyExistsException;
import com.hotel.exceptions.amenity.NoAmenitiesFoundException;
import com.hotel.exceptions.room.DuplicateRoomNumberException;
import com.hotel.exceptions.room.InvalidGuestCountException;
import com.hotel.exceptions.room.InvalidPriceRangeException;
import com.hotel.exceptions.room.InvalidRoomDataException;
import com.hotel.exceptions.room.InvalidRoomIdException;
import com.hotel.exceptions.room.NoAvailableRoomsException;
import com.hotel.exceptions.room.NoRoomFoundBetweenPriceRangeException;
import com.hotel.exceptions.room.NoRoomFoundException;
import com.hotel.exceptions.room.NoRoomsForRoomTypeException;
import com.hotel.exceptions.room.RoomAvailibilityUpdateFailedException;
import com.hotel.exceptions.roomamenity.AmenityIdNotFoundException;
import com.hotel.exceptions.roomamenity.NoAmenitiesFoundForRoomException;
import com.hotel.exceptions.roomamenity.NoRoomAmenitiesFoundException;
import com.hotel.exceptions.roomamenity.NoRoomsFoundForAmenityException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	/* Date Time ParseException Handler */
	@ExceptionHandler(DateTimeParseException.class)
	public ResponseEntity<String> dateTimeParseExceptionHandler(DateTimeParseException e) {
		return new ResponseEntity<String>("Date Was Wrong ...... Please Enter right date", HttpStatus.BAD_REQUEST);
	}

	/* Payment Exception Handler */
	@ExceptionHandler(EmptyDbNoDataException.class)
	public ResponseEntity<String> emptyDbNoDataExceptionHandler(EmptyDbNoDataException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(InvalidAmountException.class)
	public ResponseEntity<String> invalidAmountExceptionHandler(InvalidAmountException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(InvalidDateReangeException.class)
	public ResponseEntity<String> invalidDateReangeExceptionHandler(InvalidDateReangeException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.BAD_REQUEST);
	}

	/* Review Exception Handler */
	@ExceptionHandler(InvalidRatingException.class)
	public ResponseEntity<String> invalidRatingExceptionHandler(InvalidRatingException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(InvalidReservationIdException.class)
	public ResponseEntity<String> invalidReservationIdExceptionHandler(InvalidReservationIdException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(NoReviewDataException.class)
	public ResponseEntity<String> noReviewDataExceptionHandler(NoReviewDataException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.NOT_FOUND);
	}

	/* Some Global Exceptions */
	@ExceptionHandler(InvalidIdException.class)
	public ResponseEntity<String> invalidIdExceptionHandler(InvalidIdException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(IdNotFoundInDbException.class)
	public ResponseEntity<String> idNotFoundInDbExceptionHandler(IdNotFoundInDbException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.NOT_FOUND);
	}

	/* Hotel Exception Handler */
	@ExceptionHandler(HotelNotFoundException.class)
	public ResponseEntity<String> hotelNotFoundExceptionHandler(HotelNotFoundException e) {
		return new ResponseEntity<String>(e.getException_Message(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(DuplicateHotelException.class)
	public ResponseEntity<String> duplicateHotelExceptionHandler(DuplicateHotelException e) {
		return new ResponseEntity<String>(e.getEx_message(), HttpStatus.CONFLICT);
	}

	@ExceptionHandler(HotelUpdateFailedException.class)
	public ResponseEntity<String> hotelUpdateFailedExceptionHandler(HotelUpdateFailedException e) {
		return new ResponseEntity<String>(e.getEx_message(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(NoHotelsFoundException.class)
	public ResponseEntity<String> noHotelsFoundExceptionHandler(NoHotelsFoundException e) {
		return new ResponseEntity<String>(e.getEx_message(), HttpStatus.NOT_FOUND);
	}

	/* RoomType Exception Handler */
	@ExceptionHandler(DuplicateRoomTypeException.class)
	public ResponseEntity<String> duplicateRoomTypeExceptionHandler(DuplicateRoomTypeException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.CONFLICT);
	}

	@ExceptionHandler(InvalidOccupancyException.class)
	public ResponseEntity<String> invalidOccupancyExceptionHandler(InvalidOccupancyException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(InvalidPriceException.class)
	public ResponseEntity<String> invalidPriceExceptionHandler(InvalidPriceException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(InvalidRoomTypeIdException.class)
	public ResponseEntity<String> invalidRoomTypeIdExceptionHandler(InvalidRoomTypeIdException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(NoRoomTypesFoundException.class)
	public ResponseEntity<String> noRoomTypesFoundExceptionHandler(NoRoomTypesFoundException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(RoomTypeNotFoundException.class)
	public ResponseEntity<String> roomTypeNotFoundExceptionHandler(RoomTypeNotFoundException e) {
		return new ResponseEntity<String>(e.getException_message(), HttpStatus.NOT_FOUND);
	}

	/* Room Exception Handler */
	@ExceptionHandler(InvalidRoomIdException.class)
	public ResponseEntity<String> invalidRoomIdExceptionHandler(InvalidRoomIdException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(InvalidRoomDataException.class)
	public ResponseEntity<String> invalidRoomDataExceptionHandler(InvalidRoomDataException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(NoRoomFoundException.class)
	public ResponseEntity<String> noRoomFoundExceptionHandler(NoRoomFoundException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(NoAvailableRoomsException.class)
	public ResponseEntity<String> noAvailableRoomsExceptionHandler(NoAvailableRoomsException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(NoRoomsForRoomTypeException.class)
	public ResponseEntity<String> noRoomsForRoomTypeExceptionHandler(NoRoomsForRoomTypeException exception) {
		return new ResponseEntity<>(exception.getException_message(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(DuplicateRoomNumberException.class)
	public ResponseEntity<String> duplicateRoomNumberExceptionHandler(DuplicateRoomNumberException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.CONFLICT);
	}

	@ExceptionHandler(RoomAvailibilityUpdateFailedException.class)
	public ResponseEntity<String> roomAvailibilityUpdateFailedExceptionHandler(
			RoomAvailibilityUpdateFailedException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	// sahil portion//
	@ExceptionHandler(InvalidGuestCountException.class)
	public ResponseEntity<String> handleInvalidGuestCount(InvalidGuestCountException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.BAD_REQUEST);
	}

	/* Amenity Exception Handler */
	@ExceptionHandler(NoAmenitiesFoundException.class)
	public ResponseEntity<String> noAmenitiesFoundExceptionHandler(NoAmenitiesFoundException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(AmenityAlreadyExistsException.class)
	public ResponseEntity<String> amenityAlreadyExistsExceptionHandler(AmenityAlreadyExistsException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.CONFLICT);
	}

	/* Room Amenity Exception Handler */
	@ExceptionHandler(NoAmenitiesFoundForRoomException.class)
	public ResponseEntity<String> noAmenitiesFoundForRoomExceptionHandler(NoAmenitiesFoundForRoomException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(NoRoomAmenitiesFoundException.class)
	public ResponseEntity<String> noRoomAmenitiesFoundExceptionHandler(NoRoomAmenitiesFoundException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}

	/* Reservation Exception Handler */
	@ExceptionHandler(RoomIdRequiredException.class)
	public ResponseEntity<String> handleRoomIdRequired(RoomIdRequiredException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(RoomNotFoundException.class)
	public ResponseEntity<String> handleRoomNotFound(RoomNotFoundException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(RoomNotAvailableException.class)
	public ResponseEntity<String> handleRoomNotAvailable(RoomNotAvailableException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT);
	}

	@ExceptionHandler(ReservationNotFoundException.class)
	public ResponseEntity<String> handleReservationNotFound(ReservationNotFoundException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(InvalidPhoneNumberException.class)
	public ResponseEntity<String> handleInvalidPhone(InvalidPhoneNumberException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(InvalidReservationDateOrderException.class)
	public ResponseEntity<String> handleInvalidReservationDateOrder(InvalidReservationDateOrderException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(NoReservationsFoundException.class)
	public ResponseEntity<String> handleNoReservations(NoReservationsFoundException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(PaymentNotFoundException.class)
	public ResponseEntity<String> handlePaymentNotFoundException(PaymentNotFoundException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
	}
	

	@ExceptionHandler(NoRoomFoundBetweenPriceRangeException.class)
	public ResponseEntity<String> noRoomFoundBetweenPriceRangeExceptionHandler(
			NoRoomFoundBetweenPriceRangeException ex) {
		return new ResponseEntity<>(ex.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(InvalidPriceRangeException.class)
	public ResponseEntity<String> invalidPriceRangeExceptionHandler(InvalidPriceRangeException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(AmenityIdNotFoundException.class)
	public ResponseEntity<String> amenityIdNotFoundExceptionHandler(AmenityIdNotFoundException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(NoRoomsFoundForAmenityException.class)
	public ResponseEntity<String> noRoomsFoundForAmenityExceptionHandler(NoRoomsFoundForAmenityException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<String> resourceNotFoundExceptionHandler(ResourceNotFoundException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(DataIntegrityException.class)
	public ResponseEntity<String> dataIntegrityExceptionHandler(DataIntegrityException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.BAD_GATEWAY);
	}
	
	
	@ExceptionHandler(NoUpcomingReservationsFoundException.class)
	public ResponseEntity<String> noUpcomingReservationsFoundExceptionHandler(NoUpcomingReservationsFoundException exception) {
		return new ResponseEntity<>(exception.getExceptionmsg(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }


    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<String> handleNullPointerException(NullPointerException e) {
        return ResponseEntity.badRequest().body("A required field is missing or null");
    }

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<String> handleInvalidInputException(InvalidInputException e) {
        return new ResponseEntity<>(e.getString(), HttpStatus.BAD_REQUEST);
    }

}