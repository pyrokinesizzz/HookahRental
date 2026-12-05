package ru.hookahrental.domain;

public class Address {
    private final String city;
    private final String street;
    private final String house;
    private final String apartment;

    public Address(String city, String street, String house, String apartment) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City cannot be empty");
        }
        if (street == null || street.isBlank()) {
            throw new IllegalArgumentException("Street cannot be empty");
        }
        if (house == null || house.isBlank()) {
            throw new IllegalArgumentException("House cannot be empty");
        }

        this.city = city;
        this.street = street;
        this.house = house;
        this.apartment = apartment;
    }

    public String getCity() {
        return city;
    }

    public String getStreet() {
        return street;
    }

    public String getHouse() {
        return house;
    }

    public String getApartment() {
        return apartment;
    }

    @Override
    public String toString() {
        return city + ", " + street + ", " + house
                + (apartment == null || apartment.isBlank()
                ? "" : ", кв. " + apartment);
    }
}
