package com.example.model;

public class UserRecord {
	
	//only two permitted records
	public sealed interface Person permits User, Admin {}
	
	//each type implements Person interface
	public record User(int id, String name, String email) implements Person{}    
	
	public record Admin(int id, String name, String email, String permission) implements Person {}
}
