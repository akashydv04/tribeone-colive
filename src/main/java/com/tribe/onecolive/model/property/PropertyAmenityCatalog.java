package com.tribe.onecolive.model.property;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class PropertyAmenityCatalog {

  private static final List<PropertyAmenityOption> OPTIONS =
      List.of(
          option("HIGH_SPEED_WIFI_BROADBAND", "High-speed Wi-Fi / Broadband", "Essential & Utilities"),
          option("POWER_BACKUP", "Power backup (Inverter / DG set)", "Essential & Utilities"),
          option(
              "WATER_SUPPLY",
              "24/7 Water supply (with RO / drinking water purifier)",
              "Essential & Utilities"),
          option("GEYSER_HOT_WATER", "Geyser / Hot water", "Essential & Utilities"),
          option("AIR_CONDITIONING", "Air conditioning (Split / Window AC)", "Essential & Utilities"),
          option("CEILING_FANS_LED_LIGHTING", "Ceiling fans & LED lighting", "Essential & Utilities"),
          option("BED_WITH_MATTRESS_PILLOW", "Bed with mattress & pillow", "Room & Furnishings"),
          option("WARDROBE_CUPBOARD", "Wardrobe / Cupboard", "Room & Furnishings"),
          option(
              "STUDY_TABLE_CHAIR",
              "Study table & chair (popular for working professionals & students)",
              "Room & Furnishings"),
          option("CURTAINS_BLINDS", "Curtains / Blinds", "Room & Furnishings"),
          option(
              "ATTACHED_BATHROOM_WESTERN_TOILET",
              "Attached bathroom / Western toilet",
              "Room & Furnishings"),
          option("BALCONY_TERRACE_ACCESS", "Balcony / Terrace access", "Room & Furnishings"),
          option("REFRIGERATOR", "Refrigerator", "Kitchen & Appliances"),
          option("WASHING_MACHINE", "Washing machine", "Kitchen & Appliances"),
          option("MICROWAVE_INDUCTION_COOKTOP", "Microwave / Induction cooktop", "Kitchen & Appliances"),
          option("GAS_PIPELINE_LPG", "Gas pipeline / LPG connection", "Kitchen & Appliances"),
          option("MODULAR_KITCHEN_CABINETS", "Modular kitchen / Cabinets", "Kitchen & Appliances"),
          option(
              "WATER_KETTLE_COMMON_KITCHEN",
              "Water kettle / Common kitchen access (for co-living/PGs)",
              "Kitchen & Appliances"),
          option(
              "SECURITY_GATED_COMMUNITY",
              "24/7 Security guard / Gated community",
              "Building, Safety & Parking"),
          option("CCTV_SURVEILLANCE", "CCTV surveillance", "Building, Safety & Parking"),
          option("BIOMETRIC_SMART_LOCK", "Biometric / Smart lock entry", "Building, Safety & Parking"),
          option("LIFT_ELEVATOR", "Lift / Elevator", "Building, Safety & Parking"),
          option(
              "COVERED_OPEN_PARKING",
              "Covered / Open two-wheeler & four-wheeler parking",
              "Building, Safety & Parking"),
          option("FIRE_SAFETY_EQUIPMENT", "Fire safety equipment", "Building, Safety & Parking"),
          option(
              "REGULAR_CLEANING_HOUSEKEEPING",
              "Regular room cleaning / Housekeeping",
              "Housekeeping & Maintenance"),
          option(
              "COMMON_AREA_MAINTENANCE",
              "Common area maintenance",
              "Housekeeping & Maintenance"),
          option(
              "LAUNDRY_IRONING_SERVICE",
              "Laundry / Ironing service",
              "Housekeeping & Maintenance"),
          option("GARBAGE_COLLECTION", "Garbage collection", "Housekeeping & Maintenance"),
          option(
              "PLUMBER_ELECTRICIAN_SUPPORT",
              "On-demand plumber / electrician support",
              "Housekeeping & Maintenance"),
          option("GYM_FITNESS_CENTER", "Gym / Fitness center", "Lifestyle & Extras"),
          option("COMMON_LOUNGE_TV_AREA", "Common lounge / TV area", "Lifestyle & Extras"),
          option(
              "COWORKING_QUIET_STUDY_ZONE",
              "Co-working space / Quiet study zone",
              "Lifestyle & Extras"),
          option("ROOFTOP_GARDEN_AREA", "Rooftop / Garden area", "Lifestyle & Extras"),
          option(
              "VISITOR_FRIENDLY_FLEXIBLE_TIMINGS",
              "Visitor-friendly / Flexible timings",
              "Lifestyle & Extras"),
          option("PET_FRIENDLY", "Pet-friendly", "Lifestyle & Extras"));

  private static final Map<String, PropertyAmenityOption> OPTIONS_BY_KEY =
      OPTIONS.stream()
          .collect(Collectors.toUnmodifiableMap(PropertyAmenityOption::key, Function.identity()));

  private PropertyAmenityCatalog() {}

  public static List<PropertyAmenityOption> getOptions() {
    return OPTIONS;
  }

  public static void validate(Map<String, Object> amenities) {
    if (amenities == null) {
      return;
    }

    for (Map.Entry<String, Object> amenity : amenities.entrySet()) {
      PropertyAmenityOption option = OPTIONS_BY_KEY.get(amenity.getKey());
      if (option == null) {
        throw new IllegalArgumentException("Unknown amenity key: " + amenity.getKey());
      }
      if (!option.valueType().accepts(amenity.getValue())) {
        throw new IllegalArgumentException(
            "Amenity "
                + amenity.getKey()
                + " must have a "
                + option.valueType().getJsonValue()
                + " value.");
      }
    }
  }

  private static PropertyAmenityOption option(String key, String label, String category) {
    return new PropertyAmenityOption(key, label, category, AmenityValueType.BOOLEAN);
  }
}
