package com.poemaster.entity.map;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("poemmaster_city")
public class City {

    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String cityCode;
    
    private String cityName;
    
    private String alias;
    
    private String description;
    
    private String landmark;
    
    private String imageUrl;
    
    private Double latitude;
    
    private Double longitude;
    
    private Integer points;
    
    private Integer unlockThreshold;
    
    private Integer deleted;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}