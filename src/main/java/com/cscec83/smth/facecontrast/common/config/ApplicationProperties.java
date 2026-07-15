package com.cscec83.smth.facecontrast.common.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class ApplicationProperties {

    @Value("${pic_path}")
    private String picPath;

    @Value("${projectCode}")
    private String projectCode;


    @Value("${projectName}")
    private String projectName;


    @Value("${laborUrl}")
    private String laborUrl;

}
