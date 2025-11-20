package com.example.demo.Repostiory;

import com.example.demo.Entity.DeliveryAddress;
import com.example.demo.Entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryAddressRepository extends JpaRepository<DeliveryAddress, Long> {
   
	
	List<DeliveryAddress> findByCustomer(AppUser user);
  
    


	boolean existsByCustomerAndAddressLineAndCityAndStateAndPincodeAndAddressType(AppUser user, String addressLine,
			String city, String state, String pincode, String addressType);


	
	
}
