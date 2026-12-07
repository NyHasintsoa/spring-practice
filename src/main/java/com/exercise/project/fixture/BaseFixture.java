package com.exercise.project.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.github.javafaker.Faker;

public abstract class BaseFixture<T> {

    private Faker faker;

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

    public abstract void store(T data);

    public abstract T create();

}
