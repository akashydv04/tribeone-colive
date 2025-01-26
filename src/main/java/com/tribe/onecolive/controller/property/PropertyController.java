package com.tribe.onecolive.controller.property;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/property")
public class PropertyController {

    @Autowired
    private PropertyService propertyService;

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @PostMapping("/addProperty")
    public ResponseEntity<APIResponse> postMethodName(@RequestBody PropertyDetailsRequest request) {
        if (request == null) {
            return ResponseEntity.ok(new APIResponse(false, "Bad Request", null));
        }

        APIResponse result = propertyService.addProperty(request);
        
        if (result == null) {
            return ResponseEntity.internalServerError().body(new APIResponse(false, "Internal Server Error", null));
        }
        
        return ResponseEntity.ok(result);
    }

    //update properties
    @SuppressWarnings({ "rawtypes", "unchecked" })
    @PostMapping("/updateProperty")
    public ResponseEntity<APIResponse> updateProperty(@RequestBody PropertyDetailsRequest request) {
        if (request == null) {
            return ResponseEntity.ok(new APIResponse(false, "Bad Request", null));
        }
        APIResponse result = propertyService.updateProperty(request);
        if (result == null) {
            return ResponseEntity.internalServerError().body(new APIResponse(false, "Internal Server Error", null));
        }
        return ResponseEntity.ok(result);
    }

    //get properties by user id
    @SuppressWarnings({ "rawtypes", "unchecked" })
    @GetMapping("/getPropertiesByUserId")
    public ResponseEntity<APIResponse> getPropertiesByUserId() {
        APIResponse result = propertyService.getPropertiesByUserId();
        if (result == null) {
            return ResponseEntity.internalServerError().body(new APIResponse(false, "Internal Server Error", null));
        }
        return ResponseEntity.ok(result);
    }
    
    
}
