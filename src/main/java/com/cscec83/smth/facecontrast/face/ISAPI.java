package com.cscec83.smth.facecontrast.face;

import com.cscec83.smth.facecontrast.common.sdk.HCNetSDK;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * 功能：透传接口实现，透传ISAPI命令
 */
@Service
@Slf4j
public class ISAPI {
    final HCNetSDK hCNetSDK;

    public ISAPI(HCNetSDK hCNetSDK) {
        this.hCNetSDK = hCNetSDK;
    }

    /**
     * SDK透传ISAPI协议报文接口
     *
     * @param lUserID
     * @param url
     * @param inputXml 输入报文
     * @return
     */
    public String sdk_isapi(int lUserID, String url, String inputXml) {
        String strOutXML = "";
        //输入参数
        HCNetSDK.NET_DVR_XML_CONFIG_INPUT struXMLInput = new HCNetSDK.NET_DVR_XML_CONFIG_INPUT();
        struXMLInput.read();

        struXMLInput.dwSize = struXMLInput.size();

        HCNetSDK.BYTE_ARRAY stringRequest = new HCNetSDK.BYTE_ARRAY(1024);
        stringRequest.read();

        //输入ISAPI协议命令   批量查询人脸库命令：GET /ISAPI/Intelligent/FDLib
        System.arraycopy(url.getBytes(), 0, stringRequest.byValue, 0, url.length());
        stringRequest.write();
        struXMLInput.lpRequestUrl = stringRequest.getPointer();
        struXMLInput.dwRequestUrlLen = url.length();

        //输入XML文本，GET命令不传输入文本
        int inputDataLen = 0;
        inputDataLen = inputXml.getBytes(StandardCharsets.UTF_8).length;

        if (inputDataLen > 0) {
            HCNetSDK.BYTE_ARRAY stringInBuffer = new HCNetSDK.BYTE_ARRAY(inputDataLen);
            stringInBuffer.read();
            System.arraycopy(inputXml.getBytes(StandardCharsets.UTF_8), 0, stringInBuffer.byValue, 0, inputDataLen);
            stringInBuffer.write();
            struXMLInput.lpInBuffer = stringInBuffer.getPointer();
            struXMLInput.dwInBufferSize = inputDataLen;
        } else {
            struXMLInput.lpInBuffer = null;
            struXMLInput.dwInBufferSize = 0;
        }
        struXMLInput.write();
        HCNetSDK.BYTE_ARRAY stringXMLOut = new HCNetSDK.BYTE_ARRAY(2 * 1024 * 1024);
        stringXMLOut.read();
        HCNetSDK.BYTE_ARRAY struXMLStatus = new HCNetSDK.BYTE_ARRAY(1024);
        struXMLStatus.read();

        HCNetSDK.NET_DVR_XML_CONFIG_OUTPUT struXMLOutput = new HCNetSDK.NET_DVR_XML_CONFIG_OUTPUT();
        struXMLOutput.read();
        struXMLOutput.dwSize = struXMLOutput.size();
        struXMLOutput.lpOutBuffer = stringXMLOut.getPointer();
        struXMLOutput.dwOutBufferSize = stringXMLOut.size();
        struXMLOutput.lpStatusBuffer = struXMLStatus.getPointer();
        struXMLOutput.dwStatusSize = struXMLStatus.size();
        struXMLOutput.write();

        if (!hCNetSDK.NET_DVR_STDXMLConfig(lUserID, struXMLInput, struXMLOutput)) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_STDXMLConfig失败，错误号: " + iErr + "，URL: " + url);
            return null;
        } else {
            stringXMLOut.read();
            log.debug("输出文本大小：" + struXMLOutput.dwReturnedXMLSize);
            //打印输出XML文本
            strOutXML = new String(stringXMLOut.byValue).trim();
            //log.debug(strOutXML);
            struXMLStatus.read();
            String strStatus = new String(struXMLStatus.byValue).trim();
            log.debug(strStatus);

            return strOutXML;
        }
    }
}
