# Property Amenities API

This guide documents the amenity catalogue and how the Flutter/mobile or web frontend sends and reads amenities when creating or updating a property.

## Base URL and authentication

The API is served by the existing backend. Use the backend host configured for your environment:

```text
https://<backend-host>/api/property/amenities
```

If the frontend API client already has `/api/` in its base URL, call the relative endpoint `property/amenities` rather than adding `/api` again. Property-owner routes require the normal access token:

```http
Authorization: Bearer <access-token>
Content-Type: application/json
```

The authenticated user must have the `PROPERTY_OWNER` role.

## 1. Load available amenity options

```http
GET /api/property/amenities
```

The response uses the backend's standard `APIResponse` envelope:

```json
{
  "success": true,
  "message": "Property amenities retrieved successfully",
  "data": [
    {
      "key": "HIGH_SPEED_WIFI_BROADBAND",
      "label": "High-speed Wi-Fi / Broadband",
      "category": "Essential & Utilities",
      "valueType": "boolean"
    },
    {
      "key": "PET_FRIENDLY",
      "label": "Pet-friendly",
      "category": "Lifestyle & Extras",
      "valueType": "boolean"
    }
  ]
}
```

Use `key` as the property JSON key and `label` for display. Do not send the label as the key. `valueType` is the input type to render and validate. All current options use `boolean` and represent whether the amenity is available. The API's type contract also supports `number` and `string` definitions if the catalogue is extended later.

### Current options

| Category | Key | Display label | Value type |
|---|---|---|---|
| Essential & Utilities | `HIGH_SPEED_WIFI_BROADBAND` | High-speed Wi-Fi / Broadband | boolean |
| Essential & Utilities | `POWER_BACKUP` | Power backup (Inverter / DG set) | boolean |
| Essential & Utilities | `WATER_SUPPLY` | 24/7 Water supply (with RO / drinking water purifier) | boolean |
| Essential & Utilities | `GEYSER_HOT_WATER` | Geyser / Hot water | boolean |
| Essential & Utilities | `AIR_CONDITIONING` | Air conditioning (Split / Window AC) | boolean |
| Essential & Utilities | `CEILING_FANS_LED_LIGHTING` | Ceiling fans & LED lighting | boolean |
| Room & Furnishings | `BED_WITH_MATTRESS_PILLOW` | Bed with mattress & pillow | boolean |
| Room & Furnishings | `WARDROBE_CUPBOARD` | Wardrobe / Cupboard | boolean |
| Room & Furnishings | `STUDY_TABLE_CHAIR` | Study table & chair (popular for working professionals & students) | boolean |
| Room & Furnishings | `CURTAINS_BLINDS` | Curtains / Blinds | boolean |
| Room & Furnishings | `ATTACHED_BATHROOM_WESTERN_TOILET` | Attached bathroom / Western toilet | boolean |
| Room & Furnishings | `BALCONY_TERRACE_ACCESS` | Balcony / Terrace access | boolean |
| Kitchen & Appliances | `REFRIGERATOR` | Refrigerator | boolean |
| Kitchen & Appliances | `WASHING_MACHINE` | Washing machine | boolean |
| Kitchen & Appliances | `MICROWAVE_INDUCTION_COOKTOP` | Microwave / Induction cooktop | boolean |
| Kitchen & Appliances | `GAS_PIPELINE_LPG` | Gas pipeline / LPG connection | boolean |
| Kitchen & Appliances | `MODULAR_KITCHEN_CABINETS` | Modular kitchen / Cabinets | boolean |
| Kitchen & Appliances | `WATER_KETTLE_COMMON_KITCHEN` | Water kettle / Common kitchen access (for co-living/PGs) | boolean |
| Building, Safety & Parking | `SECURITY_GATED_COMMUNITY` | 24/7 Security guard / Gated community | boolean |
| Building, Safety & Parking | `CCTV_SURVEILLANCE` | CCTV surveillance | boolean |
| Building, Safety & Parking | `BIOMETRIC_SMART_LOCK` | Biometric / Smart lock entry | boolean |
| Building, Safety & Parking | `LIFT_ELEVATOR` | Lift / Elevator | boolean |
| Building, Safety & Parking | `COVERED_OPEN_PARKING` | Covered / Open two-wheeler & four-wheeler parking | boolean |
| Building, Safety & Parking | `FIRE_SAFETY_EQUIPMENT` | Fire safety equipment | boolean |
| Housekeeping & Maintenance | `REGULAR_CLEANING_HOUSEKEEPING` | Regular room cleaning / Housekeeping | boolean |
| Housekeeping & Maintenance | `COMMON_AREA_MAINTENANCE` | Common area maintenance | boolean |
| Housekeeping & Maintenance | `LAUNDRY_IRONING_SERVICE` | Laundry / Ironing service | boolean |
| Housekeeping & Maintenance | `GARBAGE_COLLECTION` | Garbage collection | boolean |
| Housekeeping & Maintenance | `PLUMBER_ELECTRICIAN_SUPPORT` | On-demand plumber / electrician support | boolean |
| Lifestyle & Extras | `GYM_FITNESS_CENTER` | Gym / Fitness center | boolean |
| Lifestyle & Extras | `COMMON_LOUNGE_TV_AREA` | Common lounge / TV area | boolean |
| Lifestyle & Extras | `COWORKING_QUIET_STUDY_ZONE` | Co-working space / Quiet study zone | boolean |
| Lifestyle & Extras | `ROOFTOP_GARDEN_AREA` | Rooftop / Garden area | boolean |
| Lifestyle & Extras | `VISITOR_FRIENDLY_FLEXIBLE_TIMINGS` | Visitor-friendly / Flexible timings | boolean |
| Lifestyle & Extras | `PET_FRIENDLY` | Pet-friendly | boolean |

## 2. Add a property

```http
POST /api/property/addProperty
```

Keep sending the existing property fields. Add an optional `amenities` object keyed by catalogue `key` values:

```json
{
  "propertyName": "Maple Residency",
  "propertyAddress": "12 Example Road",
  "propertyDescription": "Furnished co-living property",
  "noOfRooms": "8",
  "propertyType": "Apartment",
  "propertyPrice": "50000",
  "propertyLocation": "Bengaluru",
  "pricePerRooms": "10000",
  "defaultRoomType": "DOUBLE",
  "propertyImage": [],
  "amenities": {
    "HIGH_SPEED_WIFI_BROADBAND": true,
    "POWER_BACKUP": true,
    "COVERED_OPEN_PARKING": false,
    "PET_FRIENDLY": true
  }
}
```

`amenities` may be omitted or set to `null`; a new property is then stored with no selected amenities and returned with an empty object (`{}`). Owner ID, email, and mobile are taken from the authenticated user. Property status is initialized by the backend.

## 3. Update a property

Preferred endpoint:

```http
PUT /api/property/update/{propertyId}
```

Send the same property fields and include `amenities` when changing the amenity selection. Update semantics:

| Request body | Result |
|---|---|
| `amenities` omitted or `null` | Keep the property's existing amenities unchanged |
| `amenities: {}` | Clear all amenities |
| `amenities: {"PET_FRIENDLY": true}` | Replace the saved amenity map with the submitted map |

The older `POST /api/property/updateProperty` route remains available and uses the `propertyId` in the request body. Prefer the path-based `PUT` route for new frontend work.

## 4. Read saved amenities

Amenities are returned in the `amenities` property whenever the backend returns a `PropertyDetailsDTO`, including:

```http
GET /api/property/getPropertiesByUserId
```

Example fragment:

```json
{
  "id": 123,
  "propertyName": "Maple Residency",
  "amenities": {
    "HIGH_SPEED_WIFI_BROADBAND": true,
    "PET_FRIENDLY": true
  }
}
```

The response remains wrapped in `APIResponse`; read the property list from `data`, then render amenity labels by joining each saved key with the catalogue response. A missing or empty amenity map means no amenities were selected.

## 5. Validation and errors

The backend validates amenity keys and values against the catalogue:

| Condition | HTTP response |
|---|---|
| Unknown key | `400 Bad Request` |
| Value does not match the option's `valueType` | `400 Bad Request` |
| Missing/expired authentication | `401 Unauthorized` |
| User lacks `PROPERTY_OWNER` role | `403 Forbidden` |

Validation errors use the standard envelope, for example:

```json
{
  "success": false,
  "message": "Amenity HIGH_SPEED_WIFI_BROADBAND must have a boolean value.",
  "data": null
}
```

Send JSON booleans (`true`/`false`), not strings such as `"true"` or numbers such as `1`. Unknown keys are rejected; refresh the catalogue rather than hard-coding labels or keys.

## 6. Frontend integration checklist

1. Fetch `/api/property/amenities` after login and group the returned options by `category`.
2. Render controls according to `valueType` (`boolean` → checkbox/switch; future `number` → numeric input; future `string` → text input).
3. Keep the catalogue key as the form state key and submit values with their JSON-native types.
4. On edit, initialize controls from the property's `amenities` map. Preserve the map if the amenity section was not edited; submit `{}` only when the user explicitly clears it.
5. On `400`, show the backend's `message` and refresh the catalogue if an option key is unknown.

## Database rollout note

Development uses Hibernate schema update, but staging validates and production disables automatic schema changes. Before deploying to those environments, apply this additive MySQL change:

```sql
ALTER TABLE list_property
  ADD COLUMN amenities_data TEXT NULL;
```
