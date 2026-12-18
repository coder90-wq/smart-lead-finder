package com.student.smartleadfinder.config;
import com.student.smartleadfinder.lead.DuplicateLeadException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(DuplicateLeadException.class) @ResponseStatus(HttpStatus.CONFLICT) Map<String,String> duplicate(DuplicateLeadException e){return Map.of("error","duplicate_email","message",e.getMessage());}
 @ExceptionHandler(MethodArgumentNotValidException.class) @ResponseStatus(HttpStatus.BAD_REQUEST) Map<String,Object> invalid(MethodArgumentNotValidException e){return Map.of("error","validation_failed","message","Please check the submitted fields.","fields",e.getBindingResult().getFieldErrors().stream().collect(java.util.stream.Collectors.toMap(x->x.getField(),x->x.getDefaultMessage(),(a,b)->a)));}
}
