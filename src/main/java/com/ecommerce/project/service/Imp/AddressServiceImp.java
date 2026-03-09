package com.ecommerce.project.service.Imp;

import com.ecommerce.project.DTO.AddressDTO;
import com.ecommerce.project.customException.ResourceNotFoundException;
import com.ecommerce.project.model.Address;
import com.ecommerce.project.model.Users;
import com.ecommerce.project.repository.AddressRepository;
import com.ecommerce.project.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImp implements AddressService {

    private final AddressRepository addressRepository;
    private final ModelMapper modelMapper;

    @Override
    public AddressDTO createNewAddress(AddressDTO addressDTO, Users user) {

        Address address = modelMapper.map(addressDTO, Address.class);
        address.setUser(user);
        Address savedAddress = addressRepository.save(address);
        return modelMapper.map(savedAddress, AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getAllAddress() {

        List<Address> addresses = addressRepository.findAll();
        List<AddressDTO> addressDTOs = addresses.stream()
                .map(address -> {

                    AddressDTO addressDTO = modelMapper.map(address, AddressDTO.class);
                    return addressDTO;
                }).toList();
        return addressDTOs;
    }

    @Override
    public AddressDTO getAddressById(Long addressId) {

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address","addressId",addressId));
        return modelMapper.map(address,AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getAddressesByUser(Users user) {

        List<Address> addresses = user.getAddress();
        List<AddressDTO> addressList = addresses.stream()
                .map(address -> modelMapper.map(address, AddressDTO.class)).toList();
        return addressList;
    }

    @Override
    public AddressDTO updateAddressById(Long addressId, AddressDTO addressDTO) {

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address","addressId",addressId));

        address.setCountry(addressDTO.getCountry());
        address.setState(addressDTO.getState());
        address.setCity(addressDTO.getCity());
        address.setStreet(addressDTO.getStreet());
        address.setPincode(addressDTO.getPincode());
        address.setBuildingName(addressDTO.getBuildingName());
        Address updatedAddress = addressRepository.save(address);
        return modelMapper.map(updatedAddress, AddressDTO.class);
    }

    @Override
    public String deleteAddressById(Long addressId) {

        Address addressFromDB = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address","addressId",addressId));
        addressRepository.delete(addressFromDB);
        return "Address deleted successfully with addressId : " + addressId;
    }
}