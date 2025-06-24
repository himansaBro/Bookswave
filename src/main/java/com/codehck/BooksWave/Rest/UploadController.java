package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.BeanHolder;
import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Book;
import com.codehck.BooksWave.Entities.Member;
import com.codehck.BooksWave.Entities.Publisher;
import com.codehck.BooksWave.Entities.Writer;
import com.codehck.BooksWave.Utils.Bus;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.codehck.BooksWave.Utils.EndpointService.convertToDTO;

@RestController
@RequestMapping("api/v1/upload")
public class UploadController {

    public static String uploadDir = "uploads/images/";

    @Autowired
    private UserService userService;

    @Operation(summary = "Upload member image", description = "Uploads an image file for a member if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Image uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "File is empty or unsupported format"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping("/member")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> uploadMemberImage(
            HttpSession session,
            @RequestParam("image") MultipartFile file) throws IOException {
        return saveImageFile(session, file, "members", userService);
    }
    @PutMapping("/member/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> setMemberImage(HttpSession session,@RequestParam("imageURL") String imageURL
    ,@PathVariable("iid")@Min(0) int iid){
        if (!userService.checkPermission(session,"CAN_UPDATE_MEMBER",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();
        Optional<Member> memberOptional=BeanHolder.instance().memberRepository.findById(iid);
        if (memberOptional.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"MEMBER_NOT_FOUND");
        Member member = memberOptional.get();
        if (!checkImageValid(imageURL)) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"IMAGE_NOT_FOUND");
        Bus<String,ResponseEntity<ReqestDTO.ApiResponse<?>>> renamedImage = EndpointService.RenameImage(imageURL,member.getId().toString());
        if (renamedImage.isError()) return renamedImage.getErr();
        String path = renamedImage.getData();
        member.setImageUrl(path);
        member = BeanHolder.instance().memberRepository.save(member);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",convertToDTO(member),0,0,1));
    }

    @Operation(summary = "Upload book image", description = "Uploads an image file for a book if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Image uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "File is empty or unsupported format"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping("/book")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> uploadBookImage(
            HttpSession session,
            @RequestParam("image") MultipartFile file) throws IOException {
        return saveImageFile(session, file, "books", userService);
    }
    @PutMapping("/book/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> setBookImage(HttpSession session,@RequestParam("imageURL") String imageURL
            ,@PathVariable("iid")@Min(0) int iid){
        if (!userService.checkPermission(session,"CAN_UPDATE_BOOK",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();

        Optional<Book> bookOptional=BeanHolder.instance().bookRepository.findById(iid);
        if (bookOptional.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"BOOK_NOT_FOUND");
        Book book = bookOptional.get();

        if (!checkImageValid(imageURL)) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"IMAGE_NOT_FOUND");
        Bus<String,ResponseEntity<ReqestDTO.ApiResponse<?>>> renamedImage = EndpointService.RenameImage(imageURL,book.getId().toString());
        if (renamedImage.isError()) return renamedImage.getErr();
        String path = renamedImage.getData();

        book.setImagePath(path);
        book = BeanHolder.instance().bookRepository.save(book);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",convertToDTO(book),0,0,1));
    }

    @Operation(summary = "Upload publisher image", description = "Uploads an image file for a publisher if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Image uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "File is empty or unsupported format"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping("/publisher")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> uploadPublisherImage(
            HttpSession session,
            @RequestParam("image") MultipartFile file) throws IOException {
        return saveImageFile(session, file, "publisher", userService);
    }
    @PutMapping("/publisher/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> setPublisherImage(HttpSession session,@RequestParam("imageURL") String imageURL
            ,@PathVariable("iid")@Min(0) int iid){
        if (!userService.checkPermission(session,"CAN_UPDATE_PUBLISHER",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();

        Optional<Publisher> publisherOptional=BeanHolder.instance().publisherRepository.findById(iid);
        if (publisherOptional.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"PUBLISHER_NOT_FOUND");
        Publisher publisher = publisherOptional.get();

        if (!checkImageValid(imageURL)) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"IMAGE_NOT_FOUND");
        Bus<String,ResponseEntity<ReqestDTO.ApiResponse<?>>> renamedImage = EndpointService.RenameImage(imageURL,publisher.getId().toString());
        if (renamedImage.isError()) return renamedImage.getErr();
        String path = renamedImage.getData();

        publisher.setImageUrl(path);
        publisher = BeanHolder.instance().publisherRepository.save(publisher);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",convertToDTO(publisher),0,0,1));
    }

    @Operation(summary = "Upload writer image", description = "Uploads an image file for a writer if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Image uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "File is empty or unsupported format"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping("/writer")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> uploadWriterImage(
            HttpSession session,
            @RequestParam("image") MultipartFile file) throws IOException {
        return saveImageFile(session, file, "writers", userService);
    }
    @PutMapping("/writer/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> setWriterImage(HttpSession session,@RequestParam("imageURL") String imageURL
            ,@PathVariable("iid")@Min(0) int iid){
        if (!userService.checkPermission(session,"CAN_UPDATE_WRITER",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();

        Optional<Writer> writerOptional=BeanHolder.instance().writerRepository.findById(iid);
        if (writerOptional.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"PUBLISHER_NOT_FOUND");
        Writer writer = writerOptional.get();

        if (!checkImageValid(imageURL)) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"IMAGE_NOT_FOUND");
        Bus<String,ResponseEntity<ReqestDTO.ApiResponse<?>>> renamedImage = EndpointService.RenameImage(imageURL,writer.getId().toString());
        if (renamedImage.isError()) return renamedImage.getErr();
        String path = renamedImage.getData();

        writer.setImagePath(path);
        writer = BeanHolder.instance().writerRepository.save(writer);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",convertToDTO(writer),0,0,1));
    }

    /**
     * Saves the uploaded image to the specified folder.
     *
     * @param session  Current HTTP session
     * @param file     Uploaded image file
     * @param folder   Target folder (e.g., 'members', 'books')
     * @param userService Used to check upload permissions
     * @return Response indicating success or failure
     * @throws IOException If file operation fails
     */
    private static ResponseEntity<ReqestDTO.ApiResponse<?>> saveImageFile(
            HttpSession session,
            MultipartFile file,
            String folder,
            UserService userService) throws IOException {

        if (!userService.checkPermission(session, "CAN_UPLOAD_IMAGE", true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();

        if (file.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "FILE_IS_EMPTY");

        Files.createDirectories(Paths.get(uploadDir + folder));

        String originalFileName = file.getOriginalFilename();
        if (originalFileName.isEmpty() || !originalFileName.contains("."))
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "Unsupported File Type");

        String extension = originalFileName.substring(originalFileName.lastIndexOf(".") + 1).toLowerCase();
        if (!List.of("png", "jpg", "jpeg").contains(extension))
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "Unsupported File Type");

        String newFileName = UUID.randomUUID() + "." + extension;
        Path newPath = Paths.get(uploadDir + folder, newFileName);

        file.transferTo(newPath);

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                Map.of("path", folder + "/" + newFileName),
                0, 0, 1));
    }

    /**
     * Checks if the given image path corresponds to an existing file.
     *
     * @param path The relative path (e.g., "writers/abc123.jpg")
     * @return true if the file exists and is readable, false otherwise
     */
    private static boolean checkImageValid(String path) {
        if (path == null || path.isBlank()) return false;

        // Construct full file path
        Path fullPath = Paths.get(uploadDir, path);

        // Check if file exists and is readable
        return Files.exists(fullPath) && Files.isRegularFile(fullPath) && Files.isReadable(fullPath);
    }
}