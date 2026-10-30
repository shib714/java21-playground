package com.example.service;

import com.example.model.UserRecord.Admin;
import com.example.model.UserRecord.Person;
import com.example.model.UserRecord.User;

public class UserService {
	public static String getPersonInfo(Person person) {
		//exhaustive switch expressopn because Persion is sealed
		return switch(person) {
		case User user -> "User: %s(%s)".formatted(user.name(), user.email());
		case Admin admin -> "Admin: %s(%s) with permissions: %s"
				.formatted(admin.name(), admin.email(), admin.permission());
		
		};
	}
	
	public static Person updateEmail(Person person, String newEmail) {
		//records are immutable, so we have to create a new one
		return switch(person) {
		case User user -> new User(user.id(), user.name(), newEmail);
		case Admin admin -> new Admin(admin.id(), admin.name(), newEmail,admin.permission());
		
		};
	}

}
