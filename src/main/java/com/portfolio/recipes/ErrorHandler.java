package com.portfolio.recipes;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@ControllerAdvice(annotations = Controller.class)
public class ErrorHandler {
    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String concurrentUpdate() { return "conflict"; }

    @ExceptionHandler(ResponseStatusException.class)
    public org.springframework.web.servlet.ModelAndView status(ResponseStatusException e) {
        var view = new org.springframework.web.servlet.ModelAndView("error");
        view.setStatus(e.getStatusCode());
        view.addObject("message", e.getReason());
        return view;
    }
}
