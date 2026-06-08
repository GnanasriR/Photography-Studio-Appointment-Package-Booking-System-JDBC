package com.studio.service;

import com.studio.dao.BookingDAO;
import com.studio.dao.CustomerDAO;
import com.studio.util.ActiveBookingException;
import com.studio.util.DBUtil;
import com.studio.util.SlotAlreadyBookedException;
import com.studio.util.ValidationException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

import com.studio.bean.Booking;
import com.studio.bean.Customer;

public class BookingService {
	CustomerDAO custDao = new CustomerDAO();
	BookingDAO bookingDao = new BookingDAO();
	public Customer viewCustomerDetails(String customerID) throws ValidationException{
		  if(customerID == null ||customerID.trim().isEmpty()) {

		            throw new ValidationException("Customer ID is Empty or doesnot exist!");
		        }

		        return custDao.findCustomer(customerID);
	}
	//-----------------------------------------------------------------------------//
	public List<Customer>viewAllCustomers() throws ClassNotFoundException, SQLException {
		return custDao.viewAllCustomers();
	}
	
//============================================================================================
	public boolean addNewCustomer(Customer customer)throws ValidationException {
		boolean found = false;
		if(customer.getFullName() == null || customer.getFullName().trim().isEmpty()) {
			throw new ValidationException("Name cannot be Empty!");
		}
		 if(customer.getMobile() == null ||
			       customer.getMobile().trim().isEmpty()) {

	      throw new ValidationException( "Mobile cannot be empty");
		 }

		if(customer.getEmail() == null ||
				       !customer.getEmail().contains("@")) {
	
		throw new ValidationException("Invalid Email");
	    }
		String pkg = customer.getPreferredPackage();

	    if(!pkg.equalsIgnoreCase("BASIC") &&
	       !pkg.equalsIgnoreCase("PREMIUM") &&
	       !pkg.equalsIgnoreCase("WEDDING") &&
	       !pkg.equalsIgnoreCase("PORTRAIT")) {

	        throw new ValidationException("Invalid Package Type");
	    }

	    Customer existing =custDao.findCustomer(customer.getCustomerID());

	    if(existing != null) {
	    		throw new ValidationException( "Customer ID already exists");
	    }
	    return custDao.insertCustomer(customer);
	}
//--------------------------------------------------------------------
	public boolean removeCustomer(String customerID)throws ValidationException , ActiveBookingException {
		
		if(customerID == null || customerID.trim().isEmpty()) {
    		throw new ValidationException( "Customer ID cannot be Empty!");
			
		}
		List<Booking> bookings = new ArrayList<>();
		bookings = bookingDao.findBookingsByCustomer(customerID);
		for(Booking booking : bookings) {
			  if(booking.getStatus().equalsIgnoreCase("BOOKED")
				        || booking.getStatus().equalsIgnoreCase("RESCHEDULED")) {
		throw new ActiveBookingException( "Customer has active bookings");
		 }
		}

	    Customer customer = custDao.findCustomer(customerID);
	    if(customer == null) {
	        return false;
	    }
		return custDao.deleteCustomer(customerID);
		
	}
	//--------------------------------------------------------------- -----------------------------
	public boolean createBooking(String customerID,Date shootDate,String startTime,
			String endTime,String packageType) throws ValidationException, SlotAlreadyBookedException, ClassNotFoundException, SQLException{
		if(customerID == null || customerID.trim().isEmpty()) 
    		throw new ValidationException( "Customer ID cannot be Empty!");
		if(shootDate == null || shootDate.before( new java.sql.Date(System.currentTimeMillis())))
			throw new ValidationException("Shooting date cannot be empty or should not be in the past!");
		 if(startTime.compareTo(endTime) >= 0) {
		        throw new ValidationException("Start Time must be before End Time");
		    }
		    if(!packageType.equalsIgnoreCase("BASIC") &&
		       !packageType.equalsIgnoreCase("PREMIUM") &&
		       !packageType.equalsIgnoreCase("WEDDING") &&
		       !packageType.equalsIgnoreCase("PORTRAIT")) {

		        throw new ValidationException("Invalid Package Type");
		    }
		   Customer customer = custDao.findCustomer(customerID);
		   if(customer == null) {
			   return false;
		   }
		   List<Booking> bookings =bookingDao.findBookingsForDate((java.sql.Date) shootDate);
		   for(Booking b : bookings) {

		        if(b.getStatus().equalsIgnoreCase("BOOKED")
		        || b.getStatus().equalsIgnoreCase("RESCHEDULED")) {

		            boolean overlap =
		                    startTime.compareTo(b.getEndTime()) < 0
		                 && endTime.compareTo(b.getStartTime()) > 0;

		            if(overlap) {
		                throw new SlotAlreadyBookedException("Selected slot already booked");
		            }
		        }
		    }
		   Connection con = DBUtil.getDBConnection();
		    con.setAutoCommit(false);
		   Booking booking = new Booking();

		    booking.setBookingID(
		            bookingDao.generateBookingID());

		    booking.setCustomerID(customerID);
		    booking.setShootDate((java.sql.Date) shootDate);
		    booking.setStartTime(startTime);
		    booking.setEndTime(endTime);
		    booking.setPackageType(packageType);
		    booking.setStatus("BOOKED");
		    try {
		        bookingDao.recordBooking(booking);
		        con.commit();
		        return true;
		    } catch(Exception e) {
		        con.rollback();
		        return false;
		    }
	}
	//======================================================================================================
	public boolean rescheduleBooking(int bookingID,java.sql.Date newShootDate,
			String newStartTime,String newEndTime) throws ValidationException, 
	SlotAlreadyBookedException, ClassNotFoundException, SQLException {
		if(bookingID < 0) throw new ValidationException("BOOKING ID must be positive!");
		if(newStartTime.compareTo(newEndTime) >= 0) {
	        throw new ValidationException("Start Time must be before End Time");
	    }
		if(newShootDate == null || newShootDate.before( new java.sql.Date(System.currentTimeMillis())))
			throw new ValidationException("Shooting date cannot be empty or should not be in the past!");
		 
		
		Booking booking = bookingDao.findBookingById(bookingID);
		if(booking == null || booking.getStatus().equalsIgnoreCase("CANCELLED")|| booking.getStatus().equalsIgnoreCase("COMPLETED"))
		return false;
		
		List<Booking> bookings =bookingDao.findBookingsForDate(newShootDate);
		   for(Booking b : bookings) {

		        if(b.getStatus().equalsIgnoreCase("BOOKED")
		        || b.getStatus().equalsIgnoreCase("RESCHEDULED")) {

		            boolean overlap =
		                    newStartTime.compareTo(b.getEndTime()) < 0
		                 && newEndTime.compareTo(b.getStartTime()) > 0;

		            if(overlap) {
		                throw new SlotAlreadyBookedException("Selected slot already booked");
		            }
		        }
		   }
		   Connection con = DBUtil.getDBConnection();
		    con.setAutoCommit(false);
		    try {
				 bookingDao.updateBookingSlot(bookingID, newShootDate, newStartTime, newEndTime);
		        con.commit();
		        return true;
		    } catch(Exception e) {
		        con.rollback();
		        return false;
		    }
		   		
	}
	//------------------------------------------------------------------------------------------------------
	public boolean cancelBooking(int bookingID) throws ValidationException, SQLException, ClassNotFoundException {
		if(bookingID < 0) throw new ValidationException("BOOKING ID must be positive!");
		Booking booking = bookingDao.findBookingById(bookingID);
		if(booking == null || booking.getStatus().equalsIgnoreCase("CANCELLED")|| booking.getStatus().equalsIgnoreCase("COMPLETED"))
			return false;	
	Connection con = DBUtil.getDBConnection();
    con.setAutoCommit(false);
    try {
    		bookingDao.updateBookingStatus(bookingID,"CANCELLED");
    		con.commit();
        return true;
    } catch(Exception e) {
        con.rollback();
        return false;
    }

	}
}
