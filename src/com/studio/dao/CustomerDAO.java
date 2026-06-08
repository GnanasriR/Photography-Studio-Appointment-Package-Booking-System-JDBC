package com.studio.dao;
import com.studio.bean.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.studio.util.*;
public class CustomerDAO {
	public Customer findCustomer(String	customerID) {
		Customer customer = null;
		String sql = "SELECT * FROM CUSTOMER_TBL WHERE customer_ID = ?";
		
		try { Connection con = DBUtil.getDBConnection();
		PreparedStatement ps = con.prepareStatement(sql);
		ps.setString(1, customerID);
		ResultSet rs = ps.executeQuery();
		while(rs.next()) {
			customer = new Customer();
			customer.setCustomerID(rs.getString("customer_ID"));
			customer.setFullName(rs.getString("FULL_NAME"));
			customer.setMobile(rs.getString("MOBILE"));
            customer.setPreferredPackage(
                    rs.getString("PREFERRED_PACKAGE"));
			
		}
			
		}catch(Exception e) {
			System.out.println(e);
		}
		return customer;
	}
	//--------------------------------------------------------------------------------------
	public List<Customer> viewAllCustomers() throws ClassNotFoundException, SQLException{
		List<Customer> customers = new ArrayList<>();
		String sql = "SELECT * FROM CUSTOMER_TBL";
		try (Connection con = DBUtil.getDBConnection();
	             Statement st = con.createStatement()){
				ResultSet rs = st.executeQuery(sql);
			   while (rs.next()) {

	                Customer customer = new Customer();

	                customer.setCustomerID(
	                        rs.getString("CUSTOMER_ID"));
	                customer.setFullName(
	                        rs.getString("FULL_NAME"));
	                customer.setEmail(
	                        rs.getString("EMAIL"));
	                customer.setMobile(
	                        rs.getString("MOBILE"));
	                customer.setPreferredPackage(
	                        rs.getString("PREFERRED_PACKAGE"));

	                customers.add(customer);
	            }
			
		}
		return customers;	
	}
	//--------------------------------------------------------------------------------------------
	public boolean insertCustomer(Customer customer) {
		String sql = "INSERT INTO CUSTOMER_TBL VALUES(?,?,?,?,?)";
        try (Connection con = DBUtil.getDBConnection();
        		PreparedStatement ps = con.prepareStatement(sql)){
        	 ps.setString(1, customer.getCustomerID());
             ps.setString(2, customer.getFullName());
             ps.setString(3, customer.getEmail());
             ps.setString(4, customer.getMobile());
             ps.setString(5, customer.getPreferredPackage());

             if( ps.executeUpdate() > 0)
            	 return true;

		
		
	} catch (ClassNotFoundException | SQLException e) {
		e.printStackTrace();
	}
		return false;
}
	//--------------------------------------------------------------------------------------------
    public boolean deleteCustomer(String customerID) {

	String sql = "DELETE FROM CUSTOMER_TBL WHERE CUSTOMER_ID=?";
    try (Connection con = DBUtil.getDBConnection();
    		PreparedStatement ps = con.prepareStatement(sql)){
    	 ps.setString(1, customerID);
    	 if( ps.executeUpdate() > 0)
        	 return true;
    }catch (ClassNotFoundException | SQLException e) {
		e.printStackTrace();
	}
		return false;
  }
}
