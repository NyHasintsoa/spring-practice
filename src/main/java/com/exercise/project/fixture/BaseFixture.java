package com.exercise.project.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.github.javafaker.Faker;

public abstract class BaseFixture<T> {

    private final Faker faker;

    private static final int MIN_DIGITS_AFTER_PLUS = 8;
    private static final int MAX_DIGITS_AFTER_PLUS = 15;

    public BaseFixture() {
        faker = Faker.instance(Locale.ENGLISH);
    }

    public Faker faker() {
        return faker;
    }

    public List<T> createMany(Integer number) {
        List<T> datas = new ArrayList<T>();
        for (int i = 0; i < number; i++) {
            datas.add(create());
        }

        return datas;
    }

    protected String generateInternationalPhone() {
        return faker.regexify(
            "\\+[1-9][0-9]{" + (MIN_DIGITS_AFTER_PLUS - 1) + "," + (MAX_DIGITS_AFTER_PLUS - 1) + "}"
        );
    }

    protected String generateInternationalPhone(
        String countryCode, int subscriberDigits
    ) {
        if (countryCode == null || !countryCode.matches("[1-9][0-9]*")) {
            throw new IllegalArgumentException("Country code must contain digits only and not start with 0");
        }
        int totalDigits = countryCode.length() + subscriberDigits;
        if (subscriberDigits < 1 || totalDigits > MAX_DIGITS_AFTER_PLUS) {
            throw new IllegalArgumentException("Total digits after '+' must be between 1 and " + MAX_DIGITS_AFTER_PLUS);
        }

        return "+" + countryCode + faker.regexify("[0-9]{" + subscriberDigits + "}");
    }

    public abstract void store(T data);

    public abstract T create();

}
