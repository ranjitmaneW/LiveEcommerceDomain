package com.example.demo.Controller;

import com.example.demo.Entity.*;
import com.example.demo.Repostiory.AppUserRepository;
import com.example.demo.Repostiory.DeliveryAddressRepository;
import com.example.demo.Repostiory.OrderRepository;
import com.example.demo.Repostiory.ProductRepository;

import lombok.RequiredArgsConstructor;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/address")
public class DeliveryAddressController {
@Autowired
    private  DeliveryAddressRepository addressRepository;
    @Autowired
    private  AppUserRepository appUserRepository;

    
    
    @Autowired
    private  ProductRepository productRepository;
    @Autowired
    private  OrderRepository orderRepository;
    
    

    @PostMapping("/init")
    public ResponseEntity<?> initiateCheckout(@RequestParam("productId") Long productId, Authentication auth) {

        // 1. Get logged-in customer
        AppUser customer = appUserRepository.findByEmail(auth.getName());

        // 2. Get selected delivery address
        DeliveryAddress selectedAddress = addressRepository.findByCustomer(customer)
                .stream()
                .filter(DeliveryAddress::isSelected)
                .findFirst()
                .orElse(null);

        if (selectedAddress == null) {
            return ResponseEntity.badRequest().body("❌ No delivery address selected.");
        }

        // 3. Get selected product
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            return ResponseEntity.badRequest().body("❌ Product not found.");
        }

        if (product.getStockQuantity() <= 0) {
            return ResponseEntity.badRequest().body("❌ Product out of stock.");
        }

        // 4. Create and save order
        Order order = Order.builder()
                .customer(customer)
                .product(product)
                .deliveryAddress(selectedAddress)
                .status("PLACED")
                .orderDate(java.time.LocalDateTime.now())
                .build();

        orderRepository.save(order);

        // 5. Reduce product stock
        product.setStockQuantity(product.getStockQuantity() - 1);
        productRepository.save(product);

        return ResponseEntity.ok("✅ Order placed successfully with delivery to: " + selectedAddress.getAddressLine());
    }
    
    
    @PostMapping("/add")
    public ResponseEntity<?> saveOrUpdateAddress(@RequestBody DeliveryAddress address, Authentication authentication) {
        String username = authentication.getName();
        Optional<AppUser> optionalUser = appUserRepository.findByUsername(username);

        if (!optionalUser.isPresent()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User not found or unauthorized.");
        }

        AppUser user = optionalUser.get();

        // If updating an existing address
        if (address.getId() != null) {
            Optional<DeliveryAddress> optionalExisting = addressRepository.findById(address.getId());

            if (optionalExisting.isPresent()) {
                DeliveryAddress existingAddress = optionalExisting.get();

                if (!existingAddress.getCustomer().getId().equals(user.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are not allowed to update this address.");
                }

                existingAddress.setFullName(address.getFullName());
                existingAddress.setPhoneNumber(address.getPhoneNumber());
                existingAddress.setAddressLine(address.getAddressLine());
                existingAddress.setCity(address.getCity());
                existingAddress.setState(address.getState());
                existingAddress.setPincode(address.getPincode());
                existingAddress.setAddressType(address.getAddressType());
                existingAddress.setSelected(address.isSelected());
                existingAddress.setCustomer(user);

                DeliveryAddress saved = addressRepository.save(existingAddress);
                return ResponseEntity.ok(saved);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Address not found.");
            }
        } else {
            // Check for duplicate address before saving
            boolean duplicateExists = addressRepository.existsByCustomerAndAddressLineAndCityAndStateAndPincodeAndAddressType(
                user,
                address.getAddressLine(),
                address.getCity(),
                address.getState(),
                address.getPincode(),
                address.getAddressType()
            );

            if (duplicateExists) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Address already exists.");
            }

            // No duplicate found — safe to save
            address.setCustomer(user);
            address.setSelected(false);
            DeliveryAddress saved = addressRepository.save(address);
            return ResponseEntity.ok(saved);
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyAddresses(Authentication auth) {
        Optional<AppUser> optionalUser = appUserRepository.findByUsername(auth.getName());

        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User not found or unauthorized.");
        }

        AppUser user = optionalUser.get();
        List<DeliveryAddress> addresses = addressRepository.findByCustomer(user);
        return ResponseEntity.ok(addresses);
    }



    // 🔸 Select address
    @PostMapping("/select/{id}")
    public ResponseEntity<?> selectAddress(@PathVariable("id") Long id, Authentication auth) {
        AppUser user = appUserRepository.findByEmail(auth.getName());

        // Deselect all current addresses
        List<DeliveryAddress> all = addressRepository.findByCustomer(user);
        for (DeliveryAddress a : all) {
            a.setSelected(false);
        }
        addressRepository.saveAll(all);

        // Set the new one
        DeliveryAddress selected = addressRepository.findById(id).orElse(null);
        if (selected == null || !selected.getCustomer().getId().equals(user.getId())) {
            return ResponseEntity.badRequest().body("Invalid address");
        }

        selected.setSelected(true);
        addressRepository.save(selected);

        return ResponseEntity.ok("Address selected for delivery.");
    }

    
    @PutMapping("/edit/{id}")
    public ResponseEntity<?> editAddress(@PathVariable("id") Long id,
                                         @RequestBody DeliveryAddress newAddress,
                                         Authentication auth) {
        Optional<AppUser> user = appUserRepository.findByUsername(auth.getName()); // ✅ use username

        if (user == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User not found or unauthorized.");
        }

        Optional<DeliveryAddress> optionalAddress = addressRepository.findById(id);
        if (!optionalAddress.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Address not found.");
        }

        DeliveryAddress existing = optionalAddress.get();

        if (existing.getCustomer() == null || !existing.getCustomer().getId().equals(user.get())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are not allowed to update this address.");
        }

        existing.setFullName(newAddress.getFullName());
        existing.setPhoneNumber(newAddress.getPhoneNumber());
        existing.setAddressLine(newAddress.getAddressLine());
        existing.setCity(newAddress.getCity());
        existing.setState(newAddress.getState());
        existing.setPincode(newAddress.getPincode());
        existing.setAddressType(newAddress.getAddressType());
        existing.setSelected(newAddress.isSelected());

        DeliveryAddress updated = addressRepository.save(existing);
        return ResponseEntity.ok(updated);
    }

}





/*



{
  "fullName": "John Doe",
  "phoneNumber": "1234567890",
  "addressLine": "123 Main St",
  "city": "Springfield",
  "state": "Illinois",
  "pincode": "62701",
  "addressType": "Home",
  "selected": false,
  "customer": {
    "id": 1
  }
}



*/
/*{
"username":"Mane Sir",
"password":"mane123"


}*/


/*
 * {
"username":"kinm",
"password":"kim12"


}
 * 
 * 
 * 
 * 
 * */




