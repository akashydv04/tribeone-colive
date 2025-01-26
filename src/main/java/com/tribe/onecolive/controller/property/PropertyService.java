package com.tribe.onecolive.controller.property;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.util.Utils;

@Service
public class PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UserRepository userRepository;

    @SuppressWarnings({ "rawtypes", "unchecked" })
    public APIResponse addProperty(PropertyDetailsRequest request) {
        User user = Utils.getCurrentAuthenticatedUser(userRepository);

        if (user == null) {
            return new APIResponse(false, "User not found", null);
        }

        try {
            request.setPropertyOwner(user.getId().toString());
            request.setPropertyOwnerEmail(user.getEmail());
            request.setPropertyOwnerMobile(user.getMobileNumber());

            PropertyDetailsDTO property = new PropertyDetailsDTO(
                request.getPropertyName(),
                request.getPropertyAddress(),
                request.getPropertyDescription(),
                request.getNoOfRooms(),
                request.getPropertyType(),
                "Available",
                request.getPropertyPrice(),
                request.getPropertyOwner(),
                request.getPropertyImage(),
                request.getPropertyLocation(),
                request.getPropertyOwnerEmail(),
                request.getPropertyOwnerMobile(),
                request.getPricePerRooms()
            );

            propertyRepository.save(property);
            return new APIResponse(true, "Property added successfully", property);
        } catch (Exception e) {
            return new APIResponse(false, e.getMessage(), null);
        }
    }

    //update properties
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public APIResponse updateProperty(PropertyDetailsRequest request) {
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        if (user == null) {
            return new APIResponse(false, "User not found", null);
        }
        try {
            PropertyDetailsDTO property = propertyRepository.findById(request.getPropertyId()).orElse(null);
            if (property == null) {
                return new APIResponse(false, "Property not found", null);
            }
            request.setPropertyOwner(user.getId().toString());
            request.setPropertyOwnerEmail(user.getEmail());
            request.setPropertyOwnerMobile(user.getMobileNumber());
            property.setPropertyName(request.getPropertyName());
            property.setPropertyAddress(request.getPropertyAddress());
            property.setPropertyDescription(request.getPropertyDescription());
            property.setNoOfRooms(request.getNoOfRooms());
            property.setPropertyType(request.getPropertyType());
            property.setPropertyStatus(request.getPropertyStatus());
            property.setPropertyPrice(request.getPropertyPrice());
            property.setPropertyOwner(request.getPropertyOwner());
            property.setPropertyImage(request.getPropertyImage());
            property.setPropertyLocation(request.getPropertyLocation());
            property.setPropertyOwnerEmail(request.getPropertyOwnerEmail());
            property.setPropertyOwnerMobile(request.getPropertyOwnerMobile());
            property.setPricePerRooms(request.getPricePerRooms());
            propertyRepository.save(property);
            return new APIResponse(true, "Property updated successfully", property);
        } catch (Exception e) {
            return new APIResponse(false, e.getMessage(), null);
        }
    }

    
    //get properties by userid
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public APIResponse getPropertiesByUserId() {
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        if (user == null) {
            return new APIResponse(false, "User not found", null);
        }
        try {
            return new APIResponse(true, "Properties fetched successfully", propertyRepository.findByPropertyOwner(user.getId().toString()));
        } catch (Exception e) {
            return new APIResponse(false, e.getMessage(), null);
        }
        
    }
    
}
