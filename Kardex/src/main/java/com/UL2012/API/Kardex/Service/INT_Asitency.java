package com.UL2012.API.Kardex.Service;
import com.UL2012.API.Kardex.Models.DTO.AsistencyQueryDto;
import com.UL2012.API.Kardex.Models.Entity.Asitencia;
import com.UL2012.API.Kardex.Utils.Message;
import com.google.zxing.NotFoundException;
import com.google.zxing.WriterException;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface INT_Asitency {
   ResponseEntity<?> BusquedaByQueryParams(Map<String,String> headers,AsistencyQueryDto dto) throws Exception;
    ResponseEntity<?> RegisterAsistency(Map<String,String> headers, String dto);
    void RegisterAsistencyByQRCode() throws NotFoundException, IOException, WriterException;
    ResponseEntity<?> UpdateAsistency(Map<String,String> headers) throws NotFoundException, IOException, WriterException;
    public Message Register_Report_Asistency(LocalDate date, String Code)throws SQLException;
}
