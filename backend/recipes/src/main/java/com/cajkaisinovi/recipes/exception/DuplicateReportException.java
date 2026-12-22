package com.cajkaisinovi.recipes.exception;

public class DuplicateReportException extends RuntimeException {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public DuplicateReportException() {
        super("You have already reported this item.");
    }
}