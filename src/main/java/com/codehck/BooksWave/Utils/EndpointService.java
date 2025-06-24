package com.codehck.BooksWave.Utils;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.DTO.ResponseDTO;
import com.codehck.BooksWave.Entities.*;
import com.codehck.BooksWave.app.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class EndpointService {
    public static <T,ID> ResponseEntity<ReqestDTO.ApiResponse<?>> GETList(HttpSession session, UserService userService, JpaRepository<T,ID> repo, String permission, Integer page, Integer size){
        // Permission check --> validation --> Fletch Entities --> return
        if (!userService.checkPermission(session,permission,true))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ReqestDTO.ApiResponse<>(
                    false,
                    "NO_PERMISSION",
                    null,
                    0,0,0));

        if (page==null) page = 0;
        if (size==null) size = CONSTENT.DEFAULT_PAGE_SIZE;
        if (size>CONSTENT.DEFAULT_MAX_PAGE_SIZE) size = CONSTENT.DEFAULT_MAX_PAGE_SIZE;

        Page<T> memberLevels = repo.findAll(PageRequest.of(page,size));
        List<T> EntityList = memberLevels.getContent();
        List<ResponseDTO.ResponseEntry> DTOList = new ArrayList<>();
        for (T entity:EntityList){
            DTOList.add(convertToDTO(entity));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                DTOList,
                page,
                memberLevels.getTotalPages(),
                memberLevels.getNumberOfElements()
        ));
    }
    public static <T,ID> ResponseEntity<ReqestDTO.ApiResponse<?>> GETEntity(HttpSession session,UserService userService,JpaRepository<T,ID> repo,String permission,ID mlID){
        //Permission Check --> Fletch memberLevel --> return Error or data
        if (!userService.checkPermission(session,permission,true))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ReqestDTO.ApiResponse<>(false,"NO_PERMISSION",null,0,0,0));

        Optional<T> entity = repo.findById(mlID);
        if (entity.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ReqestDTO.ApiResponse<>(
                false,
                "NOT_FOUND",
                null,
                0,0,0
        ));

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",convertToDTO(entity.get()),0,0,1));
    }


    public static <T,ID> ResponseEntity<ReqestDTO.ApiResponse<?>> POSTEntity(HttpSession session,UserService userService,JpaRepository<T,ID> repo,String permission,T entity){
        // permission Check --> get Data --> setDelected false --> Add --> send
        if (!userService.checkPermission(session,permission,true)) return ReqestDTO.ApiResponse.NO_PERMISSION();

        T savedEntity = repo.save(entity);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",convertToDTO(savedEntity),0,0,1));
    }
    public static Bus<String,ResponseEntity<ReqestDTO.ApiResponse<?>>> RenameImage(String URL, String DID){
        String uploadDir = "uploads/images/";
        Path OriginalPath = Paths.get(uploadDir,URL);
        if (!(URL.indexOf("/")==URL.lastIndexOf("/"))) return new Bus<String, ResponseEntity<ReqestDTO.ApiResponse<?>>>().withError(ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"Cannot reslove image path"),3);
        if (!Files.exists(OriginalPath)) return new Bus<String, ResponseEntity<ReqestDTO.ApiResponse<?>>>().withError(ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND,"Image_Not_Found"),1);
        String renamedFile = DID+"_"+URL.substring(URL.lastIndexOf("/"));
        Path renamedPath = Paths.get(uploadDir,URL.split("/")[0],renamedFile);
        try {
            Files.move(OriginalPath,renamedPath);
        }catch (Exception e){
            return new Bus<String, ResponseEntity<ReqestDTO.ApiResponse<?>>>().withError(ReqestDTO.ApiResponse.ERROR(HttpStatus.INTERNAL_SERVER_ERROR,"File_Rename_failed"),2);
        }
        return new Bus<String, ResponseEntity<ReqestDTO.ApiResponse<?>>>().of(URL.split("/")[0]+renamedFile);
    }

    public static <T,ID> ResponseEntity<ReqestDTO.ApiResponse<?>> PUTEntity(HttpSession session,UserService userService,JpaRepository<T,ID> repo,String permission,T entity,ID id){
        //check Permission --> check is exist --> update --> send
        if (!userService.checkPermission(session,permission,true)) return ReqestDTO.ApiResponse.NO_PERMISSION();
        if (repo.findById(id).isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND,"ENTITY_NOT_FOUND");
        T savedEntity = repo.save(entity);

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",convertToDTO(savedEntity),0,0,1));
    }
    public static <T,ID> Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>,T> ValidateUntilDelete(HttpSession session, UserService userService, String permission, JpaRepository<T,ID> repo,ID id){
        if (!userService.checkPermission(session,permission,true))
            return new Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>, T>().of(ReqestDTO.ApiResponse.NO_PERMISSION());

        Optional<T> userLevel = repo.findById(id);
        if (userLevel.isEmpty())
            return new Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>, T>().of(ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND,"ENTITY_NOT_FOUNd"));
        return new Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>, T>().withError(userLevel.get(),0);
    }

    /**
     * after taking 200 OK from first Method, look is is safe to Delete and set DeleteParas
     * @param validated is Delecteable = True, Don't Delete = false
     * @param entity Changed Entity
     * @param repo Reposotary of EntityClass
     * @param returnID ID of entity That Return after Delete
     * @return HTTP RESPONCE codes
     * @param <T>
     * @param <ID>
     */
    public static <T,ID> ResponseEntity<ReqestDTO.ApiResponse<?>> DeleteEntity(boolean validated,T entity,JpaRepository<T,ID> repo,int returnID){
        if (!validated)
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.CONFLICT,"ENTITY_HAVE_ACTIVE_CONNECTIONS");

        repo.save(entity);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                Map.of("ID",returnID),
                0,0,0
        ));
    }


    public static <E> ResponseDTO.ResponseEntry convertToDTO(E data){
        if (data instanceof Book)
            return ResponseDTO.BookDTO.toDTO((Book) data);
        if (data instanceof Borrow)
            return ResponseDTO.BorrowDTO.toDTO((Borrow) data);
        if (data instanceof Importer)
            return ResponseDTO.ImporterDTO.toDTO((Importer)data);
        if (data instanceof Member)
            return ResponseDTO.MemberDTO.toDTO((Member) data);
        if (data instanceof MemberLevel)
            return ResponseDTO.MemberLevelDTO.toDTO((MemberLevel) data);
        if (data instanceof Publisher)
            return ResponseDTO.PublisherDTO.toDTO((Publisher) data);
        if (data instanceof Transaction)
            return ResponseDTO.TransactionDTO.toDTO((Transaction) data);
        if (data instanceof User)
            return ResponseDTO.UserDTO.toPublicDTO((User) data);
        if (data instanceof UserLevel)
            return ResponseDTO.UserLevelDTO.toDTO((UserLevel) data);
        if (data instanceof Writer)
            return ResponseDTO.WriterDTO.toDTO((Writer) data);
        return null;
    }
}
