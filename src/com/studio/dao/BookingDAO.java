package com.studio.dao;

import java.sql.*;
import java.util.*;
import java.sql.Date;

import com.studio.bean.Booking;
import com.studio.util.DBUtil;

public class BookingDAO {
	public int generateBookingID() throws ClassNotFoundException {
		int bookingID = 1;
		try {
			Connection con = DBUtil.getDBConnection();
			Statement st = con.createStatement();
			
			ResultSet rs = st.executeQuery("SELECT MAX(BOOKING_ID) FROM BOOKING_TBL");
			if(rs.next()) bookingID = rs.getInt(1)+1;
		}catch(SQLException e) {
			e.printStackTrace();
		}
		return bookingID ;
		
	}
	//------------------------------------------------------------------------------------------
public boolean recordBooking(Booking booking) throws ClassNotFoundException {
	String sql = "INSERT INTO BOOKING_TBL VALUES(?,?,?,?,?,?,?)";
    try (Connection con = DBUtil.getDBConnection();
    		PreparedStatement ps = con.prepareStatement(sql)){
    	 ps.setInt(1, booking.getBookingID());
         ps.setString(2, booking.getCustomerID());
         ps.setDate(3, booking.getShootDate());
         ps.setString(4, booking.getStartTime());
         ps.setString(5, booking.getEndTime());
         ps.setString(6, booking.getPackageType());
         ps.setString(7, booking.getStatus());

         if( ps.executeUpdate() > 0)
        	 return true;		
	}catch(SQLException e) {
		e.printStackTrace();
	}
    return false;
}
//--------------------------------------------------------------
	public boolean updateBookingStatus(int bookingID,String status) {
		String sql = "UPDATE BOOKING_TBL SET STATUS = ? WHERE BOOKING_ID = ?";
		try (Connection con = DBUtil.getDBConnection();
	    		PreparedStatement ps = con.prepareStatement(sql)){
			ps.setString(1, status);
			ps.setInt(2, bookingID);
			
			if(ps.executeUpdate() > 0)
				return true;
		}catch(SQLException | ClassNotFoundException e) {
			e.printStackTrace();
		}
		return false;
	}
	
	//----------------------------------------------------------------------------------
	
	public boolean updateBookingSlot(int bookingID,Date newShootDate,String newStartTime,String newEndTime) {
		String sql = "UPDATE BOOKING_TBL SET SHOOT_DATE = ? ,START_TIME =?, END_TIME = ? WHERE BOOKING_ID = ?";
		try (Connection con = DBUtil.getDBConnection();
	    		PreparedStatement ps = con.prepareStatement(sql)){
		ps.setDate(1, newShootDate);	
		ps.setString(2, newStartTime);
		ps.setString(3, newEndTime);
		ps.setInt(4, bookingID);
		if(ps.executeUpdate() > 0)
			return true;
	}catch(SQLException | ClassNotFoundException e) {
		e.printStackTrace();
	}
		return false;
		
	}
	
	//-----------------------------------------------------------------------------------------------------
	public List<Booking> findBookingsByCustomer(String customerID){
		List<Booking> bookings = new ArrayList<>();
		String sql = "SELECT * FROM BOOKING_TBL WHERE CUSTOMER_ID = ?";
		try (Connection con = DBUtil.getDBConnection();
	    		PreparedStatement ps = con.prepareStatement(sql)){
			
			ResultSet rs = ps.executeQuery();
			while(rs.next()) {
				
			}
		}catch(SQLException | ClassNotFoundException e) {
			e.printStackTrace();	
	}
	return bookings;
//---------------------------------------------------------------------------------------------------
	}
	public List<Booking> findBookingsForDate(Date shootDate){
		List<Booking> bookingsbyDate = new ArrayList<>();
		String sql = "SELECT * FROM BOOKING_TBL WHERE SHOOT_DATE = ?";
		try (Connection con = DBUtil.getDBConnection();
	    		PreparedStatement ps = con.prepareStatement(sql)){
			   ps.setDate(1, shootDate);
			ResultSet rs = ps.executeQuery();
			while(rs.next()) {
				Booking booking = new Booking();
				booking.setBookingID(rs.getInt("BOOKING_ID"));
				booking.setCustomerID(rs.getString("CUSTOMER_ID"));
                booking.setShootDate(rs.getDate("SHOOT_DATE"));
                booking.setStartTime(rs.getString("START_TIME"));
                booking.setEndTime(rs.getString("END_TIME"));
                booking.setPackageType(rs.getString("PACKAGE_TYPE"));
                booking.setStatus(rs.getString("STATUS"));
                bookingsbyDate.add(booking);
			}
		}catch(SQLException | ClassNotFoundException e) {
			e.printStackTrace();	
	}
		return bookingsbyDate;
	}
	//--------------------------------------------------------------------------------------------
	public Booking findBookingById(int bookingID) {

	    Booking booking = null;

	    try(Connection con = DBUtil.getDBConnection();
	        PreparedStatement ps =
	        con.prepareStatement(
	        "SELECT * FROM BOOKING_TBL WHERE BOOKING_ID=?")) {

	        ps.setInt(1, bookingID);

	        ResultSet rs = ps.executeQuery();

	        if(rs.next()) {

	            booking = new Booking();

	            booking.setBookingID(
	                    rs.getInt("BOOKING_ID"));
	            booking.setCustomerID(
	                    rs.getString("CUSTOMER_ID"));
	            booking.setShootDate(
	                    rs.getDate("SHOOT_DATE"));
	            booking.setStartTime(
	                    rs.getString("START_TIME"));
	            booking.setEndTime(
	                    rs.getString("END_TIME"));
	            booking.setPackageType(
	                    rs.getString("PACKAGE_TYPE"));
	            booking.setStatus(
	                    rs.getString("STATUS"));
	        }

	    } catch(Exception e) {
	        e.printStackTrace();
	    }

	    return booking;
	}

}
