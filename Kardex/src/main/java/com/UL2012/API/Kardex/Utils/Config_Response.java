package com.UL2012.API.Kardex.Utils;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import java.util.*;

public class Config_Response<T> {
    private final HttpHeaders headers = new HttpHeaders();
    private ResponseEntity<?> response = null;
    private int statusCode;
    private T body;
    public List<String> AllowAccessCodeOrigin = new ArrayList<>();

    public ResponseEntity<?> Config_Response(HttpHeaders headers,T body,int status ){
        return  ResponseEntity.status(status).
                headers(headers)
                .body(body);
    }
    public ResponseEntity<?>  Config_Response(Map<String, String> headers,T body,int htppstatus){
        //configuracion de headers
        boolean isvalidHeaders = Formats.validateHeaders(headers);
        response = ResponseEntity.status((isvalidHeaders)? htppstatus:400).headers((isvalidHeaders)?
         getHeaders():this.headers).body(body);
        return response;
    }

    public ResponseEntity<?>  Config_Response(Map<String, String >headers, T body){
        //configuracion de headers response
        setAllowAccessCodeOrigins("http://localhost:5173");
         validateOriginAllow(headers);
         boolean isvalidHeaders = Formats.validateHeaders(headers);
        //configuracion de response
        Optional<?> resp = Formats.validateBodyResponse(Optional.of(body));
        //configuracion httpstatus
        int httpstatus = (isvalidHeaders)? 200: 400;
        response = ResponseEntity.
                status(httpstatus).
                headers(getHeaders()).
                body(resp.get());
                return response;
    }

    public void setAllowAccessCodeOrigins( String origin){
        AllowAccessCodeOrigin.add(origin);
    }

    public ResponseEntity<?> getResponse() {
        return response;
    }

    public void setResponse(ResponseEntity<?> response) {
        this.response = response;
    }

    public HttpHeaders getHeaders() {
        return headers;
    }

    public void validateOriginAllow(Map<String,String> headers) {
            AllowAccessCodeOrigin.forEach((i)->{
                if (i.equals(headers.get("origin"))){
                    System.out.println("Accesso a utilidad de codigo");
                    this.headers.setAccessControlAllowOrigin(i);
                }else {
                    System.out.println("Acceso a consultas| no tiene permiso para la utilizacion de los datos");
                }


            });



    }
    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public T getBody() {
        return body;
    }

    public void setBody(T body) {
        this.body = body;
    }

    public List<String> getAllowAccessCodeOrigin() {
        return AllowAccessCodeOrigin;
    }

    public void setAllowAccessCodeOrigin(List<String> allowAccessCodeOrigin) {
        AllowAccessCodeOrigin = allowAccessCodeOrigin;
    }



}
