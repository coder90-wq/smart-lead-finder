package com.student.smartleadfinder.lead;
public class DuplicateLeadException extends RuntimeException { public DuplicateLeadException(String email){super("A lead with email '"+email+"' already exists.");} }
