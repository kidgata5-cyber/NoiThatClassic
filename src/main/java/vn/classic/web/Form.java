package vn.classic.web;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class Form {
    private final HttpServletRequest request;
    public Form(HttpServletRequest request) { this.request=request; }
    public String text(String name, int max) {
        String value=request.getParameter(name);
        value=value==null?"":value.strip();
        if (value.length()>max) throw new IllegalArgumentException("Nội dung "+name+" quá dài.");
        return value;
    }
    public String required(String name,int max) {
        String value=text(name,max);
        if (value.isBlank()) throw new IllegalArgumentException("Vui lòng điền đầy đủ thông tin bắt buộc.");
        return value;
    }
    public int number(String name,int fallback,int min,int max) {
        String value=text(name,20);
        if(value.isEmpty()) return fallback;
        try {
            int result=Integer.parseInt(value);
            if(result<min||result>max) throw new NumberFormatException();
            return result;
        }catch(NumberFormatException e){throw new IllegalArgumentException("Giá trị "+name+" không hợp lệ.");}
    }
    public int id() { return number("id",0,1,Integer.MAX_VALUE); }
    public BigDecimal money(String name,BigDecimal fallback) {
        String value=text(name,30);
        if(value.isEmpty() && fallback!=null) return fallback;
        try{
            BigDecimal result=new BigDecimal(value);
            if(result.signum()<0||result.compareTo(new BigDecimal("999999999999"))>0||result.scale()>2)throw new NumberFormatException();
            return result;
        }catch(NumberFormatException e){throw new IllegalArgumentException("Số tiền không hợp lệ.");}
    }
    public String phone() {
        String phone=required("phone",15);
        if(!phone.matches("[0-9+]{9,15}"))throw new IllegalArgumentException("Số điện thoại cần từ 9–15 chữ số.");
        return phone;
    }
    public String email(boolean required) {
        String email=required?required("email",150):text("email",150);
        if(!email.isBlank()&&!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))throw new IllegalArgumentException("Địa chỉ email không hợp lệ.");
        return email;
    }
    public String password(String name) {
        String value=request.getParameter(name);
        if(value==null||value.length()<6||value.length()>128)throw new IllegalArgumentException("Mật khẩu cần từ 6–128 ký tự.");
        return value;
    }
    public LocalDate date(String name,LocalDate fallback) {
        String value=text(name,10);
        try{return value.isEmpty()?fallback:LocalDate.parse(value);}
        catch(Exception e){throw new IllegalArgumentException("Ngày không hợp lệ.");}
    }
    public boolean checked(String name) { return "on".equals(request.getParameter(name)); }
}
