package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.BeanHolder;
import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.User;
import com.codehck.BooksWave.PluginSystem.BookWavePlugin.PluginResponce;
import com.codehck.BooksWave.PluginSystem.Inplim.PluginLoader;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("api/v1/report")
public class ReportController {
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getPlugins(HttpSession session){
        if (!BeanHolder.instance().userService.checkPermission(session,"CAN_GET_REPORT",true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS", PluginLoader.getPluginData(),0,1,PluginLoader.getPluginData().size()));
    }
    @PostMapping("/{plugin}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> executePlugin(HttpSession session, @PathVariable("plugin") @NotBlank String plugin, @RequestBody Map<String,Object> params){
        if (!BeanHolder.instance().userService.checkPermission(session,"CAN_GET_REPORT",true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();
        if (!PluginLoader.isPluginExist(plugin)) return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND,"Given Plugin Not found");

        Integer userID =(Integer) session.getAttribute("me");
        Optional<User> userOp = BeanHolder.instance().userRepository.findById(userID);
        if (userOp.isEmpty()) return ReqestDTO.ApiResponse.NO_PERMISSION();

        User user = userOp.get();

        PluginResponce responce = PluginLoader.executePlugin(params,plugin,user.getUsername(),user.getUserLevel().getPermissions().split(","),user.getUserLevel().getAdmin());
        if (responce.isError()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, Arrays.toString(responce.getErrors()));
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",responce.getData(),0,1,1));
    }
}
