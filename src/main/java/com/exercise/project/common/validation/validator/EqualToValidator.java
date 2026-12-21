package com.exercise.project.common.validation.validator;

import java.lang.reflect.Field;
import java.util.Objects;

import com.exercise.project.common.validation.constraints.EqualTo;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EqualToValidator implements ConstraintValidator<EqualTo, Object> {

    private String field;
    private String fieldMatch;
    private String message;

    @Override
    public void initialize(EqualTo constraintAnnotation) {
        this.field = constraintAnnotation.field();
        this.fieldMatch = constraintAnnotation.fieldMatch();
        this.message = constraintAnnotation.message();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        try {
            Object fieldValue = getFieldValue(value, field);
            Object fieldMatchValue = getFieldValue(value, fieldMatch);

            if (Objects.equals(fieldValue, fieldMatchValue)) {
                return true;
            }
        } catch (ReflectiveOperationException e) {
            return addViolation(context);
        }
        return addViolation(context);
    }

    private boolean addViolation(ConstraintValidatorContext context) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(fieldMatch)
                .addConstraintViolation();
        return false;
    }

    private Object getFieldValue(Object object, String fieldName) throws ReflectiveOperationException {
        Class<?> clazz = object.getClass();
        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(object);
            } catch (NoSuchFieldException ignored) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found on " + object.getClass().getName());
    }
}
