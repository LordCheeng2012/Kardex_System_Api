package com.UL2012.API.Kardex.Service.Implementacion;
import com.UL2012.API.Kardex.Models.DTO.AsistencyQueryDto;
import com.UL2012.API.Kardex.Models.Dao.AsistencyDao;
import com.UL2012.API.Kardex.Models.Dao.EmpleadosDao;
import com.UL2012.API.Kardex.Models.Entity.*;
import com.UL2012.API.Kardex.Utils.*;
import com.UL2012.API.Kardex.Service.INT_Asitency;
import com.google.zxing.NotFoundException;
import com.google.zxing.WriterException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.web.SortHandlerMethodArgumentResolverSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
public class ImplAsistency implements INT_Asitency {

    @Autowired
    private AsistencyDao AsisDao;
    @Autowired
    private EmpleadosDao emp;
    Message msg = new Message();
    @Override
    public ResponseEntity<?> BusquedaByQueryParams(Map<String,String> headers, AsistencyQueryDto AsistenciaQuery) {

        //implementar la logica antes de mandar a query al dao
        try {
            List<Asitencia> asis=null;
            int index=0;
            //verificar si uno de los parametros son nulos
            for (String param : AsistenciaQuery.getParams()) {
                //se crea el get de obtener los parametros en el dto
                // y se hace la validacion
                if(param !=null){
                    //si no son nulos el contador se incrementa indicando que la posicion actual
                    //esta sin nul
                    index++;
                }else{
                    //de lo contrario
                    param="";
                    //asigna un valor vacio en el indice actual
                    AsistenciaQuery.getParams().set(index,param);
                }
            }
            if(AsistenciaQuery.getFecha().isEmpty()){
                AsistenciaQuery.setFecha(null);
            }
            //devuelve la lista de asistencias
            asis = AsisDao.BusquedaByQueryParams(AsistenciaQuery.getCod_Per(),
                    AsistenciaQuery.getFecha(),
                    AsistenciaQuery.getArea(),
                    AsistenciaQuery.getTurno());
            if(asis.isEmpty()){
                msg.setCod_Msg("ERR02");
                msg.setType("Warning");
                msg.setTitle("No se encontraron registros");
                msg.setMessage("No se encontraron registros con los parametros ingresados");

            }

        } catch (Exception e) {
            msg.setCod_Msg("ERR01");
            msg.setType("Error");
            msg.setTitle("Error en la peticion");
            //msg.setMessage(e.getMessage());
            msg.setMessage("Ocurrio un error en la petición , consulte con el administrador para mas detalles");
        }
        return new Config_Response<>().Config_Response(headers,msg,msg.getCodeStatus().value());

    }
    @Override
    public ResponseEntity<?> RegisterAsistency(Map<String,String> headers, String Code_emp) {
        if (Formats.ValidateFormat("^[A-Z]{3}[0-9]{3}$", Code_emp)) {
            //si es verdadero ejecutar la insercion
            //hacer la consulta y completar sus datos faltantes
            Optional<Empleados> Empleado = emp.findById(Code_emp);
            if (Empleado.isPresent()) {
                //insertar el codigo de empleado
                Empleados empleado = Empleado.get();
                // con la asistencia registrada procedemos a insertar reporte diario
                String id = Formats.CreateID_Asistency(Code_emp);
                //verificar duplicados en assitencia
                Asitencia as = new Asitencia(id);
                as.setCod_Per(empleado.getCodigoPersonal());
                as.setArea(empleado.getArea());
                as.setTurno(empleado.getTurno());
                as.setCarrera(empleado.getCarrera());
                as.setRol(empleado.getRol());
                //LLenar los datos de fecha de registro
                LocalTime time = LocalTime.now();
                Date date = new Date();
                as.setFecha(date);
                as.setHora_Ingreso(time);
                //insertar el registro
                try {
                    //VERIFICIAR EXISTENCIA DE ASISTENCIA EN LOS REGISTROS
                    Optional<Asitencia> a = AsisDao.findById(id);
                    if (a.isPresent()) {
                        System.out.println("Existe Asistencia");
                        msg = msg.Get_Warning("Asistencia Creada",
                                "EL Empleado ya marco su asistencia", false);
                        msg.setCodeStatus(HttpStatus.CONFLICT);
                    } else {
                        //Insertar el registro para el reporte
                        AsisDao.save(as);
                        Message resRepor = Register_Report_Asistency(LocalDate.now(), Code_emp);
                        resRepor.Show_Message();
                        msg = resRepor;
                        msg.setCodeStatus(HttpStatus.CREATED);
                        msg.setMessage("Se ah registrado la asistencia para el empleado");
                    }
                } catch (RuntimeException e) {

                    System.out.println(e.getMessage());
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }

            } else {
                msg = msg.Get_Warning("No existe Empleado", "Verifique el codigo ingresado", false);
                msg.setCodeStatus(HttpStatus.NOT_FOUND);
            }

        }else {
           msg = msg.Get_Warning("Formato invalido para el codigo de registro",
                    "Parametro recibido es invalido", false);
        }
        return new Config_Response<Message>().Config_Response(headers,msg,msg.getCodeStatus().value());
    }
    public void RegisterAsistencyByQRCode() throws NotFoundException, IOException, WriterException {
        String code = Archivos.readQRCode("MSOLISAL.png");
        //this.RegisterAsistency(code);
    }
    @Override
    public  ResponseEntity<?>  UpdateAsistency(Map<String,String> headers) {
        //verficar si existe el registro de la asistencia
        //si existe el registro de asistencia
        String mensaje="";
        try {
            if(Formats.validateHeaders(headers,List.of("code","peticion"))) {
                if (!(headers.get("code").length() >= 10) || !(headers.get("peticion").length() >= 10)) {
                    //buscar al empleado
                    Optional<Asitencia> existAsis = AsisDao.findById(headers.get("code"));
                    Asitencia as = existAsis.orElse(null);
                    switch (headers.get("peticion")) {
                        case "Break":
                            mensaje = "Time of the Break";
                            System.out.println(mensaje);
                            msg.setCodeStatus(HttpStatus.valueOf((as==null)? 409:200));
                            msg.setFlag(!(as==null));
                            msg = (msg.isFlag())? msg.Get_Success("Se ah actualizado el registro",
                                    "El registro se ah actualizado correctamente",true):
                                    msg.Get_Warning("Inconsistencia","No se encontro la Asitencia",false);
                            break;
                        case "RetBreak":
                            mensaje = "Return Break";
                            System.out.println("Return Break");
                            msg.setCodeStatus(HttpStatus.valueOf((as==null)? 409:200));
                            msg.setFlag(!(as==null));
                            msg = (msg.isFlag())? msg.Get_Success("Se ah actualizado el registro",
                                    "El registro se ah actualizado correctamente",true):
                                    msg.Get_Warning("Inconsistencia","No se encontro la Asitencia",false);
                            break;
                        case "Exit":
                            mensaje = "Time of the Exit";
                            System.out.println(mensaje);
                            msg.setCodeStatus(HttpStatus.valueOf((as==null)? 409:200));
                            msg.setFlag(!(as==null));
                            msg = (msg.isFlag())? msg.Get_Success("Se ah actualizado el registro",
                                    "El registro se ah actualizado correctamente",true):
                                    msg.Get_Warning("Inconsistencia","No se encontro la Asitencia",false);
                            break;
                        default:
                            System.out.println("error peticion");
                            mensaje = "Fallo en el registro , no se detecto la petición";
                            msg.setCodeStatus(HttpStatus.BAD_REQUEST);
                            msg = msg.Get_Warning(mensaje,"no se detecto la peticion requerida",false) ;
                            break;
                    }

                } else {
                    mensaje = "Limite de caracteres exedido para codigo o peticion";
                    msg = msg.Get_Warning(mensaje,"Parametros [CODIGO Y PETICION] deben cumplir con la validacion de - maximo 10 minimo 10",false);
                }

            }else {
                System.out.println("Headers no presentes");
                msg = msg.Get_Error(mensaje,"Parametros CODIGO o PETICION no estan presentes verifique la solicitud - [Error]");
            }
        } catch (NullPointerException e) {
            return new ResponseEntity<>(msg.Get_Warning("Fallo en el registro , no se detecto la petición o codigo",e.getMessage(),false),HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(msg.Get_Error("Error Inesperado","Ocurrio un error no controlado"),HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new Config_Response<>().Config_Response(headers,msg,msg.getCodeStatus().value());
    }
    @Override
    public Message Register_Report_Asistency(LocalDate date,String Code)throws SQLException {

        try {
            Optional<Empleados> as = emp.findById(Code);
            if (as.isEmpty()) {
                msg = msg.Get_Warning("No se encontro el empleado"
                        , "Verifique el codigo ingresado",false);
            }else {
                List<Object[]> RESP = AsisDao.Asistency_Report(date, Code);
                List<Message> ParseResp = Message.ResponseMessage(RESP);
                for (Message mes : ParseResp) {
                    msg = mes;
                }
            }
            }catch(Exception exception){
                System.out.println("[Warning]: !NO SE REGISTRO REPORTE DIARIO DE REGISTRO¡ ");
                System.out.println("Causa del error :" + exception.getCause());
                System.out.println("Razón :" + exception.getMessage());
                throw new SQLException(exception.getMessage(), exception.getCause());
            }

        return msg;

    }
}
