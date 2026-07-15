package com.cscec83.smth.facecontrast.common.utils;

import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpResponse;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;

import java.io.*;
import java.nio.file.Files;
import java.util.UUID;

public class CommonMethod {

    /**
     * 读取本地文件到数组中
     *
     * @param filename 本地文件
     * @return 返回读取到的数据到 byte数组
     * @throws IOException
     */
    public static byte[] toByteArray(String filename) throws IOException {
        File file = new File(filename);
        if (!file.exists()) {
            throw new FileNotFoundException(filename);
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream((int) file.length());
        BufferedInputStream in = new BufferedInputStream(Files.newInputStream(file.toPath()));
        try {
            byte[] buffer = new byte[1024];
            int len;
            while (-1 != (len = in.read(buffer, 0, buffer.length))) {
                bos.write(buffer, 0, len);
            }
            return bos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            throw e;
        } finally {
            bos.close();
            in.close();
        }
    }


    //int 转化为字节数组
    public static byte[] intTobyte2(int num) {
        byte[] result = null;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        try {
            dos.writeInt(num);
            result = bos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    //  创建人脸库输入XML报文
    public static String xmlCreatCustomID(String ID, String Name, String customFaceLibID) {
        /*<CreateFDLibList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
        <!--req,创建人脸比对库输入参数-->
        <CreateFDLib>
        <id>
        <!--req, xs:integer,"表示list中子项个数,从"1"开始赋值,依次增加" -->
        </id>
        <name>
        <!--opt, xs:string,"人脸比对库名称"-->
        </name>
        <thresholdValue>
        <!--opt, xs:integer, "检测阈值,阈值越大检测准确率越低, 范围[0,100]"-->
        </thresholdValue>
        <customInfo>
        <!--opt, xs:string, 人脸库附加信息-->
        </customInfo>
        <customFaceLibID>
        <!--opt, xs:string, "自定义人脸库ID, 由上层下发给设备, 该ID由上层维护并确保唯一性,
        设备侧需将自定义人脸库ID与设备生成的FDID进行关联, 确保上层可通过下发人脸库ID来替代下发FDID进行后续操作"-->
            </customFaceLibID>
        </CreateFDLib>
        </CreateFDLibList>*/
        Document document1;
        Element root = DocumentHelper.createElement("CreateFDLibList");
        document1 = DocumentHelper.createDocument(root);
        Element CreateFDLib = root.addElement("CreateFDLib");
        Element id = CreateFDLib.addElement("id");
        id.setText(ID);
        Element name = CreateFDLib.addElement("name");
        name.setText(Name);
        Element thresholdValue = CreateFDLib.addElement("thresholdValue");
        thresholdValue.setText("70");
        Element CustomFaceLibID = CreateFDLib.addElement("customFaceLibID");
        CustomFaceLibID.setText(customFaceLibID);
        String requestXml = document1.asXML();
        return requestXml;
    }

    //查询人脸比对数据的输入XML报文
    public static String fCSearch_XmlCreat(String fPID) {
        Document document1;
        Element root = DocumentHelper.createElement("FCSearchDescription");
        document1 = DocumentHelper.createDocument(root);
        Element searchID = root.addElement("searchID");
        searchID.setText(String.valueOf(UUID.randomUUID()));
        Element searchResultPosition = root.addElement("searchResultPosition");
        searchResultPosition.setText("0");
        Element maxResults = root.addElement("maxResults");
        maxResults.setText("50");
        Element FDID = root.addElement("FDID");
        FDID.setText(fPID);
        Element snapStartTime = root.addElement("snapStartTime");
        snapStartTime.setText("2024-08-01T17:00:00Z");
        Element snapEndTime = root.addElement("snapEndTime");
        snapEndTime.setText("2024-08-09T11:53:00Z");
        Element faceMatchInfoEnable = root.addElement("faceMatchInfoEnable");
        faceMatchInfoEnable.setText("true");
        Element eventType = root.addElement("eventType");
        eventType.setText("whiteFaceContrast");
        Element sortord = root.addElement("sortord");
        sortord.setText("time");
        String requestXml = document1.asXML();
        return requestXml;
    }

    public static String parseTime(int time) {
        int year = (time >> 26) + 2000;
        int month = (time >> 22) & 15;
        int day = (time >> 17) & 31;
        int hour = (time >> 12) & 31;
        int min = (time >> 6) & 63;
        int second = (time) & 63;
        return year + "-" + month + "-" + day + " " + hour + ":" + min + ":" + second;
    }

    public static boolean isLinux() {
        return System.getProperty("os.name").toLowerCase().contains("linux");
    }

    public static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("windows");
    }

    /**
     * 获取resource文件夹下的文件绝对路径
     *
     * @param filePath 文件相对于resources文件夹的相对路径, 格式描述举例为 conf/XX/XX.json
     * @return
     */
    public static String getResFileAbsPath(String filePath) {
        if (filePath == null) {
            throw new RuntimeException("filePath null error!");
        }
        return System.getProperty("user.dir") + "\\src\\main\\resources\\" + filePath;
    }

    /**
     * 去掉转义空格
     *
     * @param str
     * @return
     */
    public static String myTrim(String str) {
        if (StringUtils.isBlank(str)) {
            return "";
        }
        return str.trim().replaceAll("\\u0000", "");
    }

    public static byte[] toByteArrayUrl(String picURL) {
        try {
            HttpResponse response = HttpUtils.getResponse(picURL, "", null, null);
            if (response != null) {
                try (ByteArrayOutputStream bos = new ByteArrayOutputStream(response.getEntity().getContent().available());
                     BufferedInputStream in = new BufferedInputStream(response.getEntity().getContent());) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while (-1 != (len = in.read(buffer, 0, buffer.length))) {
                        bos.write(buffer, 0, len);
                    }
                    return bos.toByteArray();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
