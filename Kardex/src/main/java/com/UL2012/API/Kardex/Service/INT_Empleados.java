package com.UL2012.API.Kardex.Service;

import com.UL2012.API.Kardex.Models.Entity.Empleados;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface INT_Empleados {

   ResponseEntity<?> SaveOrUpdateEmpleado(Map<String,String> headers,Empleados Emp);
    ResponseEntity<?> FindByIdEmpleado(String Emp, Map<String,String> headers);
    Iterable<Empleados> EMPLEADOS(Map<String,String> headers);
    ResponseEntity<?> DeleteEmp(Map<String,String> headers,String Emp);

}
