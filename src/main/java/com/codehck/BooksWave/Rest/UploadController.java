package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.app.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController("api/v1/upload")
public class UploadController {

    public static String uploadDir = "uploads/images/";
    @Autowired
    private UserService userService;

    @PostMapping("/member")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> uploadMemberImage(HttpSession session, @RequestParam("image")MultipartFile file) throws IOException{
        return saveImageFile(session,file,"members",userService);
    }
    @PostMapping("/book")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> uploadBookImage(HttpSession session, @RequestParam("image")MultipartFile file) throws IOException{
        return saveImageFile(session,file,"books",userService);
    }
    @PostMapping("/publisher")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> uploadPublisherImage(HttpSession session, @RequestParam("image")MultipartFile file) throws IOException{
        return saveImageFile(session,file,"publisher",userService);
    }
    @PostMapping("/writer")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> uploadWriterImage(HttpSession session, @RequestParam("image")MultipartFile file) throws IOException{
        return saveImageFile(session,file,"writers",userService);
    }

    private static ResponseEntity<ReqestDTO.ApiResponse<?>> saveImageFile(HttpSession session,MultipartFile file,String folder,UserService userService) throws IOException{
        if (!userService.checkPermission(session,"CAN_UPLOAD_IMAGE",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();

        if (file.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"FILE_IS_EMPTY");

        Files.createDirectories(Paths.get(uploadDir+folder));

        String OriginalfileName = file.getOriginalFilename();
        if (!OriginalfileName.contains(".")) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"Unsupported File Type");
        if (!List.of("png","jpg","jpeg").contains(OriginalfileName.substring(OriginalfileName.lastIndexOf(".")+1).toLowerCase())) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"Unsupported File Type");
        String extention = OriginalfileName.substring(OriginalfileName.lastIndexOf(".")+1);
        String newFileName = UUID.randomUUID() +"."+extention;

        Path newPath = Paths.get(uploadDir+"users",newFileName);
        file.transferTo(newPath);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS", Map.of("path",folder+"/"+newFileName),0,0,1));
    }
}
