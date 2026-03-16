package com.crescenzi.system;


import com.crescenzi.system.User;

interface Vaulty {
    boolean authenticate(in User user);
    float convertEuroToDollar(float n);
    float convertDollarToEuro(float n);
}