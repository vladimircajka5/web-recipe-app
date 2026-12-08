package com.cajkaisinovi.recipes.exception;

public class CategoryRequestConflictException extends RuntimeException{
	
	private static final long serialVersionUID = 1L;
	
	public CategoryRequestConflictException(String message) {
		super(message);
	}
}
