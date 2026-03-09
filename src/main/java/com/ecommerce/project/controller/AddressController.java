package com.ecommerce.project.controller;

import com.ecommerce.project.DTO.AddressDTO;
import com.ecommerce.project.customException.ResourceNotFoundException;
import com.ecommerce.project.model.Users;
import com.ecommerce.project.repository.UserRepository;
import com.ecommerce.project.service.AddressService;
import com.ecommerce.project.util.AuthUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AddressController {

    private final AuthUtil authUtil;
    private final AddressService addressService;

    @PostMapping("/addressess")
    public ResponseEntity<AddressDTO> createNewAddress(@Valid @RequestBody AddressDTO address){

        Users authenticatedUser = authUtil.loggedInUser();
        AddressDTO createdAddress  = addressService.createNewAddress(address,authenticatedUser);
        return new ResponseEntity<AddressDTO>(createdAddress, HttpStatus.CREATED);
    }

    @GetMapping("/addressess")
    public ResponseEntity<List<AddressDTO>> getAllAddress(){

        List<AddressDTO> addressList = addressService.getAllAddress();
        return ResponseEntity.status(HttpStatus.OK).body(addressList);
    }

    @GetMapping("/address/{addressId}")
    public ResponseEntity<AddressDTO> getAddressById(@PathVariable Long addressId){

        AddressDTO addressDTO = addressService.getAddressById(addressId);
        return new ResponseEntity<>(addressDTO,HttpStatus.OK);
    }

    @GetMapping("/addresses/by/user")
    public ResponseEntity<List<AddressDTO>> getAddressesByUser(){

        Users user = authUtil.loggedInUser();
        List<AddressDTO> addressDTOList = addressService.getAddressesByUser(user);
        return ResponseEntity.status(HttpStatus.OK).body(addressDTOList);
    }

    @PutMapping("/update/address/{addressId}")
    public ResponseEntity<AddressDTO> updateAddressById(@PathVariable Long addressId,
                                                        @Valid @RequestBody AddressDTO addressDTO){

        AddressDTO updatedAddress = addressService.updateAddressById(addressId,addressDTO);
        return new ResponseEntity<>(updatedAddress,HttpStatus.OK);
    }

    @DeleteMapping("/delete/address/{addressId}")
    public ResponseEntity<String> deleteAddressById(@PathVariable Long addressId){

        String deletedAddress = addressService.deleteAddressById(addressId);
        return ResponseEntity.status(HttpStatus.OK).body(deletedAddress);
    }
}