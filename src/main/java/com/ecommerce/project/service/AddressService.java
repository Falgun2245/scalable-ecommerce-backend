package com.ecommerce.project.service;

import com.ecommerce.project.DTO.AddressDTO;
import com.ecommerce.project.model.Users;
import jakarta.validation.Valid;

import java.util.List;

public interface AddressService {
    AddressDTO createNewAddress(AddressDTO address,Users user);

    List<AddressDTO> getAllAddress();

    AddressDTO getAddressById(Long addressId);

    List<AddressDTO> getAddressesByUser(Users user);

    AddressDTO updateAddressById(Long addressId,AddressDTO addressDTO);

    String deleteAddressById(Long addressId);
}