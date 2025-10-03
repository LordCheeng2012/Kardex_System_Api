package com.UL2012.API.Kardex.Controler;
import com.UL2012.API.Kardex.Models.Entity.Empleados;
import com.UL2012.API.Kardex.Service.INT_Empleados;
import com.UL2012.API.Kardex.Utils.Formats;
import com.UL2012.API.Kardex.Utils.Message;
import com.UL2012.API.Kardex.Utils.Config_Response;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("UL2012/API/Kardex/V1")
public class ControlerEmpleados {
    @Autowired
    private INT_Empleados Iemp;
    private final Formats formats= new Formats();
    private final Message Response = new Message();
    private Config_Response<Object> config = new Config_Response<>();
    HttpStatus  status = null;
    //METODOS-> ENDPOINTS
    @PostMapping("Empleados/Save")
    @Operation(summary = "Actualizar Empleado", description = "Permite actualizar a un empleado existente o crear uno nuevo.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Empeado  Registrado Exitosamente.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Message.class))),
            @ApiResponse(responseCode = "400", description = "No se encontro el codigo de Empleado o parametros invalidos.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Message.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Message.class)))
    })
    public ResponseEntity<?> SaveOrUpdate(@RequestHeader Map<String,String> headers, @RequestBody Empleados Emp) {
        return Iemp.SaveOrUpdateEmpleado(headers,Emp);
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/Empleados")
    @Operation(summary = "Lista Empleados", description = "Permite Listar a todos los empleados existentes.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista todos los empleados existentes.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Empleados.class))),
    })
    public ResponseEntity<?> Empleados(@RequestHeader Map<String,String> headers){
        return config.Config_Response(headers,Iemp.EMPLEADOS(headers));
    }
    @GetMapping("Empleados/{Emp}")
    @Operation(summary = "Consulta Empleado", description = "Buscar a un Empleado por su codigo personal.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Se encontro Empleado Exitosa.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Empleados.class))),
            @ApiResponse(responseCode = "204", description = "No se encontro recurso solicitado."),
            @ApiResponse(responseCode = "404", description = "No se encontro el codigo de Empleado o tipo de asistencia.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Message.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Message.class)))
    })
    public ResponseEntity<?> FindByID(@Parameter(description = "ID del Empleado con formato :^([A-Z]{3})[0-9]{3}$ ")
                                          @PathVariable("Emp") String  Emp,
                                      @RequestHeader Map<String,String> headers ){
       return Iemp.FindByIdEmpleado(Emp,headers);

    }

    @DeleteMapping("Empleados/Delete/{CodEmp}")
    @Operation(summary = "Eliminar Empleado", description = "Permite Eliminar a un empleado mediante su codigo de empleado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Se elimino al Empleado.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Message.class))),
            @ApiResponse(responseCode = "404", description = "No se encontro el codigo de Empleado o tipo de asistencia."),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Message.class)))
    })
    public ResponseEntity<?> DeleteEmp(@Parameter(description = "ID del Empleado con formato :^([A-Z]{3})[0-9]{3}$ ")
                                           @PathVariable("CodEmp") String CodEmp, @RequestHeader(required = true) Map<String,String> headers){
      return Iemp.DeleteEmp(headers,CodEmp);
    }

}
