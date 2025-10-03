package com.UL2012.API.Kardex.Service.Implementacion;
import com.UL2012.API.Kardex.Models.Dao.EmpleadosDao;
import com.UL2012.API.Kardex.Models.Entity.Empleados;
import com.UL2012.API.Kardex.Service.INT_Empleados;
import com.UL2012.API.Kardex.Utils.Formats;
import com.UL2012.API.Kardex.Utils.Message;
import com.UL2012.API.Kardex.Utils.Config_Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;


@Service
public class ImplEmpleados implements INT_Empleados {

    @Autowired
    private EmpleadosDao Empleado;
    private final Formats formats= new Formats();
    private final Message Response = new Message();
    private final Config_Response<Object> config = new Config_Response<>();
    @Transactional
    @Override
    public ResponseEntity<?> SaveOrUpdateEmpleado(Map<String,String> headers,Empleados Emp) {
        try {
            Message result = formats.ValidateObjectEmployes(Emp);
            if(result.isFlag()){
                System.out.println("flag result es :" + result.isFlag());
                Empleado.save(Emp);
                return new Config_Response<>().Config_Response(headers,Response.Get_Success("Nuevo Empleado Registrado",Emp.getCodigoPersonal(),true),201);
            }else{
                return new Config_Response<>().Config_Response(headers,Response.Get_Error(result.getMessage(),"Verifique los datos ingresados"),400);
            }

        } catch (NullPointerException e) {
            System.out.println("Error de validación , Uno de los datos recibidos es nulo");
            System.out.println("Los datos enviados no ccumplen con el esquema requerido");
            return new Config_Response<>().Config_Response(headers,Response.Get_Error("Excepcion no Controlada",
                    "Hubo un problema al procesar la solicitud,Exactamente : Los datos enviados no ccumplen con el esquema requerido"), 400);
        } catch (Exception e) {
            return new  Config_Response<>().Config_Response(headers,Response.Get_Error("Excepcion no Controlada",
                    "Hubo un problema al procesar la solicitud,Exactamente : Hubo un error en el servicio"), 500);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Iterable<Empleados> EMPLEADOS(Map<String,String> headers) {
        Iterable<Empleados> EMP = Empleado.findAll();
        EMP.forEach(enp -> System.out.println(enp.toString()));
        return EMP;

    }

    @Transactional(readOnly = true)
    @Override
    public ResponseEntity<?> FindByIdEmpleado(String Emp,Map<String,String> headers) {
        Map<String,Object> Response = new HashMap<>();
        try {
            if(!Formats.ValidateFormat("^([A-Z]{3})[0-9]{3}$",Emp)){
                Response.put("Cod","ERR01");
                Response.put("Message","Formato Incorrecto o no se encontro el recurso");
                Response.put("Details","El formato del codigo personal no es correcto");
                return config.Config_Response(headers,Response,404);
            }
            if (Empleado.findById(Emp).isPresent()) {
                return config.Config_Response(headers,Empleado.findById(Emp).get(),200);
            }else {
                Response.put("Cod", "ERR01");
                Response.put("Message", "No se ah encontrado Empleado");
                Response.put("Details", "No se ah encontrado el empleado con el codigo personal: " + Emp);
                return config.Config_Response(headers,Response, 204);
            }


        }catch (DataAccessException ex){
            Response.put("Cod","ERR01");
            Response.put("Message","No se ah encontrado Empleado");
            Response.put("Details",ex.getMessage());
            return config.Config_Response(headers,Response,404);
        }
    }

    public ResponseEntity<?> DeleteEmp(Map<String,String> headers,String Emp) {

        //mapa de errores
        Map<String,Object> Response = new HashMap<>();
        //Cuando se trata de manejar respuesta automaticas
        //debemos de retornar un objeto de tipo response entity , para  que
        // maneje segun la logica el tipo de respuesta ,como cabeceras ,parametros,token ,etc
        //todo dependiendo de su httpstatus
        //personalisar errores segun buenas practicas...
        if(!Formats.ValidateFormat("^([A-Z]{3})[0-9]{3}$",Emp)){
            Response.put("Cod","ERR01");
            Response.put("Message","Formato Incorrecto");
            Response.put("Details","El formato del codigo personal no es correcto");
            return config.Config_Response(headers,Response,404);
        }else {
            try{
                Empleados ExistEmp = (Empleado.findById(Emp).isPresent())?
                        Empleado.findById(Emp).get(): null;
                if (ExistEmp == null) {
                    Response.put("Cod", "ERR01");
                    Response.put("Message", "No se ah encontrado Empleado");
                    Response.put("Details", "No se ah encontrado el empleado con el codigo personal: " + Emp);
                    return config.Config_Response(headers,Response, 409);
                }else{
                    Empleado.delete(ExistEmp);
                    Response.put("Cod","KAR001");
                    Response.put("Message","Empleado Eliminado");
                    return  config.Config_Response(headers,Response,200);
                }

            }catch(DataAccessException exec){
                Response.put("Cod","ERR03");
                Response.put("Message","No se encontro el Empleado");
                Response.put("Detalle",exec.getMessage());
                return config.Config_Response(headers,Response,500);
            }

        }

    }
}