package com.ecommerce.cart.service.exception;

public class CartNotFoundException extends RuntimeException {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public CartNotFoundException(String msg) {
        super(msg);
    }
}