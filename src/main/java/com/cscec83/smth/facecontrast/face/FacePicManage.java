package com.cscec83.smth.facecontrast.face;

import com.cscec83.smth.facecontrast.common.sdk.HCNetSDK;
import com.cscec83.smth.facecontrast.common.utils.CommonMethod;
import com.cscec83.smth.facecontrast.common.utils.ConfigFileUtil;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.org.apache.xerces.internal.impl.dv.util.Base64;
import lombok.extern.slf4j.Slf4j;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * 功能：人脸库图片上传
 */
@Component
@Slf4j
public class FacePicManage {
    @Autowired
    HCNetSDK hCNetSDK;
    @Autowired
    ISAPI isapi;

    static String ModeData; //图片建模数据

    public void createFace(int lUserID, String FDID, String name, byte[] picbyte) {
        HCNetSDK.NET_DVR_FACELIB_COND struFaceLibCond = new HCNetSDK.NET_DVR_FACELIB_COND();
        struFaceLibCond.read();
        struFaceLibCond.dwSize = struFaceLibCond.size();
        //人脸库ID
        for (int i = 0; i < HCNetSDK.NET_SDK_MAX_FDID_LEN; i++) {
            struFaceLibCond.szFDID[i] = 0;
        }
        System.arraycopy(FDID.getBytes(), 0, struFaceLibCond.szFDID, 0, FDID.length());

        struFaceLibCond.byConcurrent = 0; //设备并发处理：0- 不开启(设备自动会建模)，1- 开始(设备不会自动进行建模)
        struFaceLibCond.byCover = 1;  //是否覆盖式导入(人脸库存储满的情况下强制覆盖导入时间最久的图片数据)：0- 否，1- 是
        struFaceLibCond.byCustomFaceLibID = 0;
        struFaceLibCond.write();

        Pointer pStruFaceLibCond = struFaceLibCond.getPointer();
        int iUploadHandle = hCNetSDK.NET_DVR_UploadFile_V40(lUserID, HCNetSDK.IMPORT_DATA_TO_FACELIB, pStruFaceLibCond, struFaceLibCond.size(), null, Pointer.NULL, 0);
        if (iUploadHandle <= -1) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadFile_V40失败，错误号" + iErr);
            return;
        } else {
            log.debug("NET_DVR_UploadFile_V40成功");
        }
        HCNetSDK.NET_DVR_SEND_PARAM_IN struSendParam = new HCNetSDK.NET_DVR_SEND_PARAM_IN();
        struSendParam.read();

        //本地jpg图片转成二进制byte数组
        HCNetSDK.BYTE_ARRAY arraybyte = new HCNetSDK.BYTE_ARRAY(picbyte.length);
        arraybyte.read();
        arraybyte.byValue = picbyte;
        arraybyte.write();
        struSendParam.pSendData = arraybyte.getPointer();
        struSendParam.dwSendDataLen = picbyte.length;
        struSendParam.byPicType = 1; //图片格式：1- jpg，2- bmp，3- png，4- SWF，5- GIF

        //图片的附加信息缓冲区  图片上添加的属性信息，性别、身份等
        //1:xml文本导入方式
//        byte[] AppendData = CommonMethod.toByteArray("E:\\2.Demo汇总\\JAVA_DEMO\\01-Windows_Demo\\超脑人脸比对\\Test\\pic\\test.Face.xml");
//        HCNetSDK.BYTE_ARRAY byteArray = new HCNetSDK.BYTE_ARRAY(AppendData.length);
//        byteArray.read();
//        byteArray.byValue = AppendData;
//        byteArray.write();
        //2:包含中文姓名的报文上传
        //
        byte[] byFDLibName = name.getBytes(StandardCharsets.UTF_8);

        HashMap<String, Object> parameter = new HashMap<>();
        parameter.put("bornTime", "2014-12-12T00:00:00Z");
        parameter.put("name", name);
        parameter.put("sex", "female");
        parameter.put("province", "11");
        parameter.put("city", "01");
        parameter.put("idNumber", name);
        parameter.put("phone", "1234567890");
        String strInBuffer1 = xmlFaceAppendData(parameter);

        int iStringSize = byFDLibName.length + strInBuffer1.length();
        HCNetSDK.BYTE_ARRAY ptrByte = new HCNetSDK.BYTE_ARRAY(iStringSize);
        System.arraycopy(strInBuffer1.getBytes(), 0, ptrByte.byValue, 0, strInBuffer1.length());
        System.arraycopy(byFDLibName, 0, ptrByte.byValue, strInBuffer1.length(), byFDLibName.length);
        ptrByte.write();

        struSendParam.pSendAppendData = ptrByte.getPointer();
        struSendParam.dwSendAppendDataLen = ptrByte.byValue.length;
        struSendParam.write();
        int iSendData = hCNetSDK.NET_DVR_UploadSend(iUploadHandle, struSendParam, Pointer.NULL);
        if (iSendData <= -1) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadSend失败，错误号" + iErr);
            return;
        }
        while (true) {
            IntByReference Pint = new IntByReference(0);
            int state = hCNetSDK.NET_DVR_GetUploadState(iUploadHandle, Pint.getPointer());
            if (state == 1) {
                log.debug("上传成功");
                //获取图片ID
                HCNetSDK.NET_DVR_UPLOAD_FILE_RET struUploadRet = new HCNetSDK.NET_DVR_UPLOAD_FILE_RET();
                boolean bUploadResult = hCNetSDK.NET_DVR_GetUploadResult(iUploadHandle, struUploadRet.getPointer(), struUploadRet.size());
                if (!bUploadResult) {
                    int iErr = hCNetSDK.NET_DVR_GetLastError();
                    log.error("NET_DVR_GetUploadResult失败，错误号" + iErr);
                } else {
                    struUploadRet.read();
                    log.debug("图片ID：" + new String(struUploadRet.sUrl, StandardCharsets.UTF_8).trim());
                }
                break;
            } else if (state == 2) {
                log.debug("进度：" + Pint.getValue());
                continue;
            }
            log.error("返回值" + state);
            break;
        }
        //关闭图片上传连接
        boolean b_Close = hCNetSDK.NET_DVR_UploadClose(iUploadHandle);
        if (!b_Close) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadSend失败，错误号" + iErr);
        }
        log.info("创建人脸成功，{}", name);
    }

    //上传人脸图片
    public void createFace(int lUserID, String FDID, String name, String picPath) throws IOException {
        HCNetSDK.NET_DVR_FACELIB_COND struFaceLibCond = new HCNetSDK.NET_DVR_FACELIB_COND();
        struFaceLibCond.read();
        struFaceLibCond.dwSize = struFaceLibCond.size();
        //人脸库ID
        for (int i = 0; i < HCNetSDK.NET_SDK_MAX_FDID_LEN; i++) {
            struFaceLibCond.szFDID[i] = 0;
        }
        System.arraycopy(FDID.getBytes(), 0, struFaceLibCond.szFDID, 0, FDID.length());

        struFaceLibCond.byConcurrent = 0; //设备并发处理：0- 不开启(设备自动会建模)，1- 开始(设备不会自动进行建模)
        struFaceLibCond.byCover = 1;  //是否覆盖式导入(人脸库存储满的情况下强制覆盖导入时间最久的图片数据)：0- 否，1- 是
        struFaceLibCond.byCustomFaceLibID = 0;
        struFaceLibCond.write();

        Pointer pStruFaceLibCond = struFaceLibCond.getPointer();
        int iUploadHandle = hCNetSDK.NET_DVR_UploadFile_V40(lUserID, HCNetSDK.IMPORT_DATA_TO_FACELIB, pStruFaceLibCond, struFaceLibCond.size(), null, Pointer.NULL, 0);
        if (iUploadHandle <= -1) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadFile_V40失败，错误号" + iErr);
            return;
        } else {
            log.debug("NET_DVR_UploadFile_V40成功");
        }
        HCNetSDK.NET_DVR_SEND_PARAM_IN struSendParam = new HCNetSDK.NET_DVR_SEND_PARAM_IN();
        struSendParam.read();

        //本地jpg图片转成二进制byte数组
        byte[] picbyte = CommonMethod.toByteArray(picPath);
        HCNetSDK.BYTE_ARRAY arraybyte = new HCNetSDK.BYTE_ARRAY(picbyte.length);
        arraybyte.read();
        arraybyte.byValue = picbyte;
        arraybyte.write();
        struSendParam.pSendData = arraybyte.getPointer();
        struSendParam.dwSendDataLen = picbyte.length;
        struSendParam.byPicType = 1; //图片格式：1- jpg，2- bmp，3- png，4- SWF，5- GIF

        //图片的附加信息缓冲区  图片上添加的属性信息，性别、身份等
        //1:xml文本导入方式
/*        byte[] AppendData = toByteArray("E:\\2.Demo汇总\\JAVA_DEMO\\01-Windows_Demo\\超脑人脸比对\\Test\\pic\\test.Face.xml");
        HCNetSDK.BYTE_ARRAY byteArray = new HCNetSDK.BYTE_ARRAY(AppendData.length);
        byteArray.read();
        byteArray.byValue = AppendData;
        byteArray.write();*/
        //2:包含中文姓名的报文上传

        /**
         <province>和<city>代表城市参数，城市代码参考：https://www.mca.gov.cn/mzsj/xzqh/2022/202201xzqh.html
         例如：浙江省杭州市 编码为：	330100	XML报文节点应为：<province>33</province><city>01</city>
         <certificateType> 证件号类型：[officerID#军官证,ID#身份证,passportID#护照,other#其他]
         */

        byte[] byFDLibName = name.getBytes(StandardCharsets.UTF_8);
        HashMap<String, Object> parameter = new HashMap<>();
        parameter.put("name", name);
        parameter.put("sex", "female");
        String strInBuffer1 = xmlFaceAppendData(parameter);
        int iStringSize = byFDLibName.length + strInBuffer1.length();
        HCNetSDK.BYTE_ARRAY ptrByte = new HCNetSDK.BYTE_ARRAY(iStringSize);
        System.arraycopy(strInBuffer1.getBytes(), 0, ptrByte.byValue, 0, strInBuffer1.length());
        System.arraycopy(byFDLibName, 0, ptrByte.byValue, strInBuffer1.length(), byFDLibName.length);
        ptrByte.write();
        struSendParam.pSendAppendData = ptrByte.getPointer();
        struSendParam.dwSendAppendDataLen = ptrByte.byValue.length;
        struSendParam.write();
        int iSendData = hCNetSDK.NET_DVR_UploadSend(iUploadHandle, struSendParam, Pointer.NULL);
        if (iSendData <= -1) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadSend失败，错误号" + iErr);
            return;
        }
        while (true) {
            IntByReference Pint = new IntByReference(0);
            int state = hCNetSDK.NET_DVR_GetUploadState(iUploadHandle, Pint.getPointer());
            if (state == 1) {
                log.debug("上传成功");
                //获取图片ID
                HCNetSDK.NET_DVR_UPLOAD_FILE_RET struUploadRet = new HCNetSDK.NET_DVR_UPLOAD_FILE_RET();
                boolean bUploadResult = hCNetSDK.NET_DVR_GetUploadResult(iUploadHandle, struUploadRet.getPointer(), struUploadRet.size());
                if (!bUploadResult) {
                    int iErr = hCNetSDK.NET_DVR_GetLastError();
                    log.error("NET_DVR_GetUploadResult失败，错误号" + iErr);
                } else {
                    struUploadRet.read();
                    log.debug("图片ID：" + new String(struUploadRet.sUrl, StandardCharsets.UTF_8).trim());
                }
                break;
            } else if (state == 2) {
                log.debug("进度：" + Pint.getValue());
                continue;
            }
            log.error("返回值" + state);
            break;
        }
        //关闭图片上传连接
        boolean b_Close = hCNetSDK.NET_DVR_UploadClose(iUploadHandle);
        if (!b_Close) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadSend失败，错误号" + iErr);
            return;
        }
    }

    //上传人脸图片
    public void createFace(int lUserID, String FDID, String t) throws IOException {
        HCNetSDK.NET_DVR_FACELIB_COND struFaceLibCond = new HCNetSDK.NET_DVR_FACELIB_COND();
        struFaceLibCond.read();
        struFaceLibCond.dwSize = struFaceLibCond.size();
        //人脸库ID
        for (int i = 0; i < HCNetSDK.NET_SDK_MAX_FDID_LEN; i++) {
            struFaceLibCond.szFDID[i] = 0;
        }
        System.arraycopy(FDID.getBytes(), 0, struFaceLibCond.szFDID, 0, FDID.length());

        struFaceLibCond.byConcurrent = 0; //设备并发处理：0- 不开启(设备自动会建模)，1- 开始(设备不会自动进行建模)
        struFaceLibCond.byCover = 1;  //是否覆盖式导入(人脸库存储满的情况下强制覆盖导入时间最久的图片数据)：0- 否，1- 是
        struFaceLibCond.byCustomFaceLibID = 0;
        struFaceLibCond.write();

        Pointer pStruFaceLibCond = struFaceLibCond.getPointer();
        int iUploadHandle = hCNetSDK.NET_DVR_UploadFile_V40(lUserID, HCNetSDK.IMPORT_DATA_TO_FACELIB, pStruFaceLibCond, struFaceLibCond.size(), null, Pointer.NULL, 0);
        if (iUploadHandle <= -1) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadFile_V40失败，错误号" + iErr);
            return;
        } else {
            log.debug("NET_DVR_UploadFile_V40成功");
        }
        HCNetSDK.NET_DVR_SEND_PARAM_IN struSendParam = new HCNetSDK.NET_DVR_SEND_PARAM_IN();
        struSendParam.read();

        //本地jpg图片转成二进制byte数组
        byte[] picbyte = CommonMethod.toByteArray("C:\\Users\\ZJBJ9587\\Downloads\\" + t + ".jpg");
        HCNetSDK.BYTE_ARRAY arraybyte = new HCNetSDK.BYTE_ARRAY(picbyte.length);
        arraybyte.read();
        arraybyte.byValue = picbyte;
        arraybyte.write();
        struSendParam.pSendData = arraybyte.getPointer();
        struSendParam.dwSendDataLen = picbyte.length;
        struSendParam.byPicType = 1; //图片格式：1- jpg，2- bmp，3- png，4- SWF，5- GIF

        //图片的附加信息缓冲区  图片上添加的属性信息，性别、身份等
        //1:xml文本导入方式
/*        byte[] AppendData = toByteArray("E:\\2.Demo汇总\\JAVA_DEMO\\01-Windows_Demo\\超脑人脸比对\\Test\\pic\\test.Face.xml");
        HCNetSDK.BYTE_ARRAY byteArray = new HCNetSDK.BYTE_ARRAY(AppendData.length);
        byteArray.read();
        byteArray.byValue = AppendData;
        byteArray.write();*/
        //2:包含中文姓名的报文上传

        /**
         <province>和<city>代表城市参数，城市代码参考：https://www.mca.gov.cn/mzsj/xzqh/2022/202201xzqh.html
         例如：浙江省杭州市 编码为：	330100	XML报文节点应为：<province>33</province><city>01</city>
         <certificateType> 证件号类型：[officerID#军官证,ID#身份证,passportID#护照,other#其他]
         */
        byte[] byFDLibName = ("测试名称" + t).getBytes("UTF-8");
        String strInBuffer1 = new String("<FaceAppendData version=\"2.0\" xmlns=\"http://www.hikvision.com/ver20/XMLSchema\"><bornTime>2014-12-12T00:00:00Z</bornTime><name>");
        String strInBuffer2 = new String("</name><sex>female</sex><province>11</province><city>01</city><certificateType>officerID</certificateType><certificateNumber>1123123123</certificateNumber><PersonInfoExtendList><PersonInfoExtend><id>1</id><enable>true</enable><name>test1</name><value>test2</value></PersonInfoExtend></PersonInfoExtendList></FaceAppendData>");
        int iStringSize = byFDLibName.length + strInBuffer1.length() + strInBuffer2.length();
        HCNetSDK.BYTE_ARRAY ptrByte = new HCNetSDK.BYTE_ARRAY(iStringSize);
        System.arraycopy(strInBuffer1.getBytes(), 0, ptrByte.byValue, 0, strInBuffer1.length());
        System.arraycopy(byFDLibName, 0, ptrByte.byValue, strInBuffer1.length(), byFDLibName.length);
        System.arraycopy(strInBuffer2.getBytes(), 0, ptrByte.byValue, strInBuffer1.length() + byFDLibName.length, strInBuffer2.length());
        ptrByte.write();
        struSendParam.pSendAppendData = ptrByte.getPointer();
        struSendParam.dwSendAppendDataLen = ptrByte.byValue.length;
        struSendParam.write();
        int iSendData = hCNetSDK.NET_DVR_UploadSend(iUploadHandle, struSendParam, Pointer.NULL);
        if (iSendData <= -1) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadSend失败，错误号" + iErr);
            return;
        }
        while (true) {
            IntByReference Pint = new IntByReference(0);
            int state = hCNetSDK.NET_DVR_GetUploadState(iUploadHandle, Pint.getPointer());
            if (state == 1) {
                log.debug("上传成功");
                //获取图片ID
                HCNetSDK.NET_DVR_UPLOAD_FILE_RET struUploadRet = new HCNetSDK.NET_DVR_UPLOAD_FILE_RET();
                boolean bUploadResult = hCNetSDK.NET_DVR_GetUploadResult(iUploadHandle, struUploadRet.getPointer(), struUploadRet.size());
                if (!bUploadResult) {
                    int iErr = hCNetSDK.NET_DVR_GetLastError();
                    log.error("NET_DVR_GetUploadResult失败，错误号" + iErr);
                } else {
                    struUploadRet.read();
                    log.debug("图片ID：" + new String(struUploadRet.sUrl, StandardCharsets.UTF_8).trim());
                }
                break;
            } else if (state == 2) {
                log.debug("进度：" + Pint.getValue());
                continue;
            }
            log.error("返回值" + state);
            break;
        }
        //关闭图片上传连接
        boolean b_Close = hCNetSDK.NET_DVR_UploadClose(iUploadHandle);
        if (!b_Close) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadSend失败，错误号" + iErr);
            return;
        }
    }

    //上传人脸图片分析，获取建模数据
    public String analysisImage(int lUserID, byte[] picbyte) throws DocumentException {
        String sURL = "POST /ISAPI/Intelligent/analysisImage/face";
        HCNetSDK.BYTE_ARRAY stringRequest = new HCNetSDK.BYTE_ARRAY(1024);
        stringRequest.read();
        stringRequest.byValue = sURL.getBytes();
        stringRequest.write();

        HCNetSDK.BYTE_ARRAY byte_array = new HCNetSDK.BYTE_ARRAY(picbyte.length);
        byte_array.read();
        byte_array.byValue = picbyte;
        byte_array.write();

        HCNetSDK.NET_DVR_XML_CONFIG_INPUT struXMLInput = new HCNetSDK.NET_DVR_XML_CONFIG_INPUT();
        struXMLInput.read();
        struXMLInput.dwSize = struXMLInput.size();
        struXMLInput.lpRequestUrl = stringRequest.getPointer();
        struXMLInput.dwRequestUrlLen = sURL.length();
        struXMLInput.lpInBuffer = byte_array.getPointer(); //图片二进制数据
        struXMLInput.dwInBufferSize = byte_array.size();
        struXMLInput.write();

        HCNetSDK.BYTE_ARRAY stringXMLOut = new HCNetSDK.BYTE_ARRAY(8 * 1024);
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
            log.error("NET_DVR_STDXMLConfig失败，错误号" + iErr);
            return null;
        } else {
            stringXMLOut.read();
            log.debug("输出文本大小：" + struXMLOutput.dwReturnedXMLSize);
            //打印输出XML文本
            String strOutXML = new String(stringXMLOut.byValue).trim();
            log.debug(strOutXML);
            Document doc = null;
            doc = DocumentHelper.parseText(strOutXML); // 将字符串转为XML
            Element rootElt = doc.getRootElement(); // 获取根节点
            Iterator iter = rootElt.elementIterator("FaceContrastTarget"); // 获取根节点下的子节点FaceContrastTarget
            while (iter.hasNext()) {
                Element recordEle = (Element) iter.next();
                ModeData = recordEle.elementTextTrim("modeData"); // 拿到FaceContrastTarget节点下的子节点modeData值
                log.debug("modeData:" + ModeData);
            }
            struXMLStatus.read();
            String strStatus = new String(struXMLStatus.byValue).trim();
            log.debug(strStatus);
            return ModeData;
        }
    }

    //上传人脸图片分析，获取建模数据
    public String analysisImage(int lUserID, String fileName) throws IOException, DocumentException {
        String sURL = "POST /ISAPI/Intelligent/analysisImage/face";
        HCNetSDK.BYTE_ARRAY stringRequest = new HCNetSDK.BYTE_ARRAY(1024);
        stringRequest.read();
        stringRequest.byValue = sURL.getBytes();
        stringRequest.write();

        //读取二进制文件
        byte[] picbyte = CommonMethod.toByteArray(fileName);
        HCNetSDK.BYTE_ARRAY byte_array = new HCNetSDK.BYTE_ARRAY(picbyte.length);
        byte_array.read();
        byte_array.byValue = picbyte;
        byte_array.write();

        HCNetSDK.NET_DVR_XML_CONFIG_INPUT struXMLInput = new HCNetSDK.NET_DVR_XML_CONFIG_INPUT();
        struXMLInput.read();
        struXMLInput.dwSize = struXMLInput.size();
        struXMLInput.lpRequestUrl = stringRequest.getPointer();
        struXMLInput.dwRequestUrlLen = sURL.length();
        struXMLInput.lpInBuffer = byte_array.getPointer(); //图片二进制数据
        struXMLInput.dwInBufferSize = byte_array.size();
        struXMLInput.write();

        HCNetSDK.BYTE_ARRAY stringXMLOut = new HCNetSDK.BYTE_ARRAY(8 * 1024);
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
            log.error("NET_DVR_STDXMLConfig失败，错误号" + iErr);
            return null;
        } else {
            stringXMLOut.read();
            log.debug("输出文本大小：" + struXMLOutput.dwReturnedXMLSize);
            //打印输出XML文本
            String strOutXML = new String(stringXMLOut.byValue).trim();
            log.debug(strOutXML);
            Document doc = null;
            doc = DocumentHelper.parseText(strOutXML); // 将字符串转为XML
            Element rootElt = doc.getRootElement(); // 获取根节点
            Iterator iter = rootElt.elementIterator("FaceContrastTarget"); // 获取根节点下的子节点FaceContrastTarget
            while (iter.hasNext()) {
                Element recordEle = (Element) iter.next();
                ModeData = recordEle.elementTextTrim("modeData"); // 拿到FaceContrastTarget节点下的子节点modeData值
                log.debug("modeData:" + ModeData);
            }
            struXMLStatus.read();
            String strStatus = new String(struXMLStatus.byValue).trim();
            log.debug(strStatus);
            return ModeData;
        }
    }


    /**
     * 查询人脸库中指定人员信息
     *
     * @param userID
     */
    public String searchPicInfo(int userID, String HumanName, String FDID) {
        /*查询指定人脸库的人脸信息*/
        String requestUrl = "POST /ISAPI/Intelligent/FDLib/FDSearch";
        String strOutXML = isapi.sdk_isapi(userID, requestUrl, searchByName_XmlCreat(FDID, HumanName));
        log.debug(strOutXML);
        return strOutXML;
    }

    /**
     * 特征值搜图
     *
     * @param userID
     * @param FDID
     * @throws DocumentException
     */
    public String modeDataSearch(int userID, String FDID, byte[] picData) throws DocumentException {
        /**按照图片搜索*/
        String ModeData = analysisImage(userID, picData);//上传图片分析，分析结果返回模型数据
        //使用模型数据检索人脸库
        String requestUrl = "POST /ISAPI/Intelligent/FDLib/FDSearch";
        String strOutXML = isapi.sdk_isapi(userID, requestUrl, fDModeDate_XmlCreat(FDID, ModeData));
        log.debug(strOutXML);
        return strOutXML;
    }

    /**
     * 特征值搜图
     *
     * @param userID
     * @param FDID
     * @throws DocumentException
     * @throws IOException
     */
    public String modeDataSearch(int userID, String FDID, String fileName) throws DocumentException, IOException {
        /**按照图片搜索*/
        String ModeData = analysisImage(userID, fileName);//上传图片分析，分析结果返回模型数据
        //使用模型数据检索人脸库
        String requestUrl = "POST /ISAPI/Intelligent/FDLib/FDSearch";
        String strOutXML = isapi.sdk_isapi(userID, requestUrl, fDModeDate_XmlCreat(FDID, ModeData));
        log.debug(strOutXML);
        return strOutXML;
    }

    /**
     * 此接口可以实现比对记录查询，抓怕记录查询
     *
     * @param userID
     */
    public String fcSearch(int userID, String FDID) {

        /**查询设备中存储的人脸比对结果信息*/
        String requestUrl = "POST /ISAPI/Intelligent/FDLib/FCSearch";
        String strOutXML = isapi.sdk_isapi(userID, requestUrl, CommonMethod.fCSearch_XmlCreat(FDID));
        log.debug(strOutXML);
        return strOutXML;
    }

    // 创建人脸库输入XML报文
    public String fDCreate_XmlCreat(String ID, String Name) {
        Map<String, Object> parameter = ConfigFileUtil.defaultSearchMap();
        parameter.put("name", Name);
        parameter.put("thresholdValue", "70");
        parameter.put("customFaceLibID", ID);
        String XmlInput = ConfigFileUtil.getReqBodyFromTemplate("/xml/CreateFDLibList.xml", parameter);
        log.info("创建人脸库输入XML报文：{}", XmlInput);
        return XmlInput;

    }

    //查询人脸比对库里的图片输入XML报文
    public String fDModeDate_XmlCreat(String sFDID, String sModeData) {
        Document document1;
        Element root = DocumentHelper.createElement("FDSearchDescription");
        document1 = DocumentHelper.createDocument(root);
        Element searchID = root.addElement("searchID");
        searchID.setText(String.valueOf(UUID.randomUUID()));
        Element searchResultPosition = root.addElement("searchResultPosition");
        searchResultPosition.setText("0");
        Element maxResults = root.addElement("maxResults");
        maxResults.setText("50");
        Element FDID = root.addElement("FDID");
        FDID.setText(sFDID);
        Element FaceModeList = root.addElement("FaceModeList");
        Element FaceMode = FaceModeList.addElement("FaceMode");
        Element ModeInfo = FaceMode.addElement("ModeInfo");
        Element similarity = ModeInfo.addElement("similarity");
        similarity.setText("80");
        Element modeData = ModeInfo.addElement("modeData");
        modeData.setText(sModeData);
        String requestXml = document1.asXML();
        log.debug(requestXml);
        return requestXml;
    }

    //查询的人员输入报文
    //ID:人脸库ID
    // Name： 人员姓名
    public String searchByName_XmlCreat(String ID, String Name) {
//        Document document1;
//        Element root = DocumentHelper.createElement("FDSearchDescription");
//        document1 = DocumentHelper.createDocument(root);
//        Element searchID = root.addElement("searchID");
//        searchID.setText(String.valueOf(UUID.randomUUID()));
//        Element maxResults = root.addElement("maxResults");
//        maxResults.setText("50");
//        Element searchResultPosition = root.addElement("searchResultPosition");
//        searchResultPosition.setText("0");
//        Element FDID = root.addElement("FDID");
//        FDID.setText(ID);
//        //如果需要查询所有，查询报文取消name节点
//        Element name = root.addElement("name");
//        name.setText(Name);
//        String requestXml = document1.asXML();
//        log.debug(requestXml);
//        return requestXml;

        Map<String, Object> parameter = ConfigFileUtil.defaultSearchMap();
        parameter.put("FDID", ID);
        parameter.put("name", Name);
        String XmlInput = ConfigFileUtil.getReqBodyFromTemplate("/xml/FDSearchDescription.xml", parameter);
        log.info("查询的人员输入报文：{}", XmlInput);
        return XmlInput;
    }

    //添加人脸附加信息报文
    public String xmlFaceAppendDataReal(Map<String, Object> parameter) {
        String XmlInput = ConfigFileUtil.getReqBodyFromTemplate("/xml/FaceAppendDataReal.xml", parameter);
        log.info("人脸信息报文：{}", XmlInput);
        return XmlInput;
    }

    //添加人脸附加信息报文
    public String xmlFaceAppendData(Map<String, Object> parameter) {
        String XmlInput = ConfigFileUtil.getReqBodyFromTemplate("/xml/FaceAppendData.xml", parameter);
        log.info("人脸信息报文：{}", XmlInput);
        return XmlInput;
//
//        Document document1;
//        Element root = DocumentHelper.createElement("FaceAppendData");
//        document1 = DocumentHelper.createDocument(root);
//        Element bornTime = root.addElement("bornTime");
//        bornTime.setText("2020-12-12T00:00:00Z");
//        Element name = root.addElement("name");
//        name.setText("test");
//        Element sex = root.addElement("sex");
//        sex.setText("male");
//        Element province = root.addElement("province");
//        province.setText("11");
//        Element city = root.addElement("city");
//        city.setText("01");
//        Element certificateType = root.addElement("certificateType");
//        certificateType.setText("officerID");
//        Element certificateNumber = root.addElement("certificateNumber");
//        certificateNumber.setText("1123123123");
//        Element PersonInfoExtendList = root.addElement("PersonInfoExtendList");
//        Element PersonInfoExtend = PersonInfoExtendList.addElement("PersonInfoExtend");
//        Element id = PersonInfoExtend.addElement("id");
//        id.setText("1");
//        Element enable = PersonInfoExtend.addElement("enable");
//        enable.setText("1");
//        Element name1 = PersonInfoExtend.addElement("name");
//        name1.setText("1");
//        Element value = PersonInfoExtend.addElement("value");
//        value.setText("1");
//        String requestXml = document1.asXML();
//        log.debug(requestXml);
//        return requestXml;
    }

    public void createFace(int lUserID, Map<String, Object> map) {
        String FDID = (String) map.get("FDID");
        HCNetSDK.NET_DVR_FACELIB_COND struFaceLibCond = new HCNetSDK.NET_DVR_FACELIB_COND();
        struFaceLibCond.read();
        struFaceLibCond.dwSize = struFaceLibCond.size();
        //人脸库ID
        for (int i = 0; i < HCNetSDK.NET_SDK_MAX_FDID_LEN; i++) {
            struFaceLibCond.szFDID[i] = 0;
        }
        System.arraycopy(FDID.getBytes(), 0, struFaceLibCond.szFDID, 0, FDID.length());

        struFaceLibCond.byConcurrent = 0; //设备并发处理：0- 不开启(设备自动会建模)，1- 开始(设备不会自动进行建模)
        struFaceLibCond.byCover = 1;  //是否覆盖式导入(人脸库存储满的情况下强制覆盖导入时间最久的图片数据)：0- 否，1- 是
        struFaceLibCond.byCustomFaceLibID = 0;
        struFaceLibCond.write();

        Pointer pStruFaceLibCond = struFaceLibCond.getPointer();
        int iUploadHandle = hCNetSDK.NET_DVR_UploadFile_V40(lUserID, HCNetSDK.IMPORT_DATA_TO_FACELIB, pStruFaceLibCond, struFaceLibCond.size(), null, Pointer.NULL, 0);
        if (iUploadHandle <= -1) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadFile_V40失败，错误号" + iErr);
            return;
        } else {
            log.debug("NET_DVR_UploadFile_V40成功");
        }
        HCNetSDK.NET_DVR_SEND_PARAM_IN struSendParam = new HCNetSDK.NET_DVR_SEND_PARAM_IN();
        struSendParam.read();

        //本地jpg图片转成二进制byte数组

        String img = (String) map.get("face");
        byte[] picbyte = Base64.decode(img);

        HCNetSDK.BYTE_ARRAY arraybyte = new HCNetSDK.BYTE_ARRAY(picbyte.length);
        arraybyte.read();
        arraybyte.byValue = picbyte;
        arraybyte.write();
        struSendParam.pSendData = arraybyte.getPointer();
        struSendParam.dwSendDataLen = picbyte.length;
        struSendParam.byPicType = 1; //图片格式：1- jpg，2- bmp，3- png，4- SWF，5- GIF
        String name = (String) map.get("name");


        //1:xml文本导入方式
        String strInBuffer1 = xmlFaceAppendDataReal(map);
        byte[] AppendData = strInBuffer1.getBytes();
        HCNetSDK.BYTE_ARRAY ptrByte = new HCNetSDK.BYTE_ARRAY(AppendData.length);
        ptrByte.read();
        ptrByte.byValue = AppendData;
        ptrByte.write();


//        byte[] byFDLibName = name.getBytes(StandardCharsets.UTF_8);
//
//        int iStringSize = byFDLibName.length + strInBuffer1.length();
//        HCNetSDK.BYTE_ARRAY ptrByte = new HCNetSDK.BYTE_ARRAY(iStringSize);
//        System.arraycopy(strInBuffer1.getBytes(), 0, ptrByte.byValue, 0, strInBuffer1.length());
//        System.arraycopy(byFDLibName, 0, ptrByte.byValue, strInBuffer1.length(), byFDLibName.length);
//        ptrByte.write();

        struSendParam.pSendAppendData = ptrByte.getPointer();
        struSendParam.dwSendAppendDataLen = ptrByte.byValue.length;
        struSendParam.write();
        int iSendData = hCNetSDK.NET_DVR_UploadSend(iUploadHandle, struSendParam, Pointer.NULL);
        if (iSendData <= -1) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadSend失败，错误号" + iErr);
            return;
        }
        while (true) {
            IntByReference Pint = new IntByReference(0);
            int state = hCNetSDK.NET_DVR_GetUploadState(iUploadHandle, Pint.getPointer());
            if (state == 1) {
                log.debug("上传成功");
                //获取图片ID
                HCNetSDK.NET_DVR_UPLOAD_FILE_RET struUploadRet = new HCNetSDK.NET_DVR_UPLOAD_FILE_RET();
                boolean bUploadResult = hCNetSDK.NET_DVR_GetUploadResult(iUploadHandle, struUploadRet.getPointer(), struUploadRet.size());
                if (!bUploadResult) {
                    int iErr = hCNetSDK.NET_DVR_GetLastError();
                    log.error("NET_DVR_GetUploadResult失败，错误号" + iErr);
                } else {
                    struUploadRet.read();
                    log.debug("图片ID：" + new String(struUploadRet.sUrl, StandardCharsets.UTF_8).trim());
                }
                break;
            } else if (state == 2) {
                log.debug("进度：" + Pint.getValue());
                continue;
            }
            log.error("返回值" + state);
            break;
        }
        //关闭图片上传连接
        boolean b_Close = hCNetSDK.NET_DVR_UploadClose(iUploadHandle);
        if (!b_Close) {
            int iErr = hCNetSDK.NET_DVR_GetLastError();
            log.error("NET_DVR_UploadSend失败，错误号" + iErr);
        }
        log.info("创建人脸成功，{}", name);
    }

    public String searchPicInfo(int lUserID, String fdid, Integer pageNo, Integer pageSize, String uuid, String name) {
        /*查询指定人脸库的人脸信息*/
        String requestUrl = "POST /ISAPI/Intelligent/FDLib/FDSearch";
        String strOutXML = isapi.sdk_isapi(lUserID, requestUrl, searchByPage(fdid, pageNo, pageSize, uuid, name));
        log.debug("00000000000{}", strOutXML);
        return strOutXML;
    }

    private String searchByPage(String fdid, Integer pageNo, Integer pageSize, String uuid, String name) {
        Map<String, Object> parameter = new HashMap<>(16);
        parameter.put("FDID", fdid);
        parameter.put("pageNo", pageNo);
        parameter.put("pageSize", pageSize);
        parameter.put("searchID", uuid);
        parameter.put("name", name);
        String XmlInput = ConfigFileUtil.getReqBodyFromTemplate("/xml/FDSearchDescription.xml", parameter);
        log.info("查询的人员输入报文：{}", XmlInput);
        return XmlInput;

    }
}
