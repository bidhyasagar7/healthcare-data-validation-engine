package com.portfolio.health;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class Rules {
 public static List<String> validate(String id,String member,String date,String amount,BigDecimal limit){
 var errors=new ArrayList<String>();
 if(!id.matches("[A-Za-z0-9-]{1,40}")) errors.add("INVALID_CLAIM_ID");
 if(!member.matches("[A-Za-z0-9-]{1,40}")) errors.add("INVALID_MEMBER_ID");
 try {if(LocalDate.parse(date).isAfter(LocalDate.now())) errors.add("FUTURE_DATE");} catch(Exception e){errors.add("INVALID_DATE");}
 try {var a=new BigDecimal(amount); if(a.signum()<=0 || a.compareTo(limit)>0 || a.scale()>2) errors.add("INVALID_AMOUNT");} catch(Exception e){errors.add("INVALID_AMOUNT");}
 return errors;
 }
}
