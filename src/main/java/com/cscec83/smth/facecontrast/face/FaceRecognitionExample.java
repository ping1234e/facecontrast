package com.cscec83.smth.facecontrast.face;

import org.opencv.core.*;
import org.opencv.core.Point;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FaceRecognitionExample {
    // 人脸检测分类器
    private static CascadeClassifier faceDetector;
    // 用于存储检测到的人脸区域
    private static List<Rect> detectedFaces = new ArrayList<>();

    public static void main(String[] args) {
        // 初始化OpenCV库
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);

        // 加载人脸检测模型
        faceDetector = new CascadeClassifier("haarcascade_frontalface_alt.xml");

        // 示例1: 从图片中检测人脸
        detectFacesInImage("input.jpg");

        // 示例2: 从摄像头实时检测人脸
        detectFacesInVideo();
    }

    /**
     * 从图片中检测人脸
     * @param imagePath 图片路径
     */
    public static void detectFacesInImage(String imagePath) {
        // 读取图片
        Mat image = Imgcodecs.imread(imagePath);
        if (image.empty()) {
            System.out.println("无法读取图片: " + imagePath);
            return;
        }

        // 转换为灰度图
        Mat grayImage = new Mat();
        Imgproc.cvtColor(image, grayImage, Imgproc.COLOR_BGR2GRAY);

        // 检测人脸
        MatOfRect faces = new MatOfRect();
        faceDetector.detectMultiScale(grayImage, faces);

        // 标记检测到的人脸
        for (Rect rect : faces.toArray()) {
            Imgproc.rectangle(image, new Point(rect.x, rect.y),
                    new Point(rect.x + rect.width, rect.y + rect.height),
                    new Scalar(0, 255, 0), 3);
        }

        // 保存结果
        Imgcodecs.imwrite("output.jpg", image);
        System.out.println("检测到 " + faces.toArray().length + " 个人脸");
    }

    /**
     * 从摄像头实时检测人脸
     */
    public static void detectFacesInVideo() {
        // 打开摄像头
        VideoCapture capture = new VideoCapture(0);
        if (!capture.isOpened()) {
            System.out.println("无法打开摄像头");
            return;
        }

        // 创建窗口显示视频
        JFrame frame = new JFrame("人脸识别");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JLabel label = new JLabel();
        frame.add(label);
        frame.pack();
        frame.setVisible(true);

        // 读取视频帧
        Mat frameMat = new Mat();
        while (capture.read(frameMat)) {
            // 转换为灰度图
            Mat grayFrame = new Mat();
            Imgproc.cvtColor(frameMat, grayFrame, Imgproc.COLOR_BGR2GRAY);

            // 检测人脸
            MatOfRect faces = new MatOfRect();
            faceDetector.detectMultiScale(grayFrame, faces);

            // 标记人脸
            for (Rect rect : faces.toArray()) {
                Imgproc.rectangle(frameMat, new Point(rect.x, rect.y),
                        new Point(rect.x + rect.width, rect.y + rect.height),
                        new Scalar(0, 255, 0), 3);
            }

            // 显示图像
            BufferedImage bufferedImage = matToBufferedImage(frameMat);
            label.setIcon(new ImageIcon(bufferedImage));
            label.updateUI();

            // 按ESC键退出
            if (waitKey(1) == 27) break;
        }

        capture.release();
        frame.dispose();
    }

    /**
     * 将Mat转换为BufferedImage
     * @param mat OpenCV Mat对象
     * @return BufferedImage
     */
    private static BufferedImage matToBufferedImage(Mat mat) {
        int type = BufferedImage.TYPE_BYTE_GRAY;
        if (mat.channels() > 1) {
            type = BufferedImage.TYPE_3BYTE_BGR;
        }
        int bufferSize = mat.channels() * mat.cols() * mat.rows();
        byte[] buffer = new byte[bufferSize];
        mat.get(0, 0, buffer);
        BufferedImage image = new BufferedImage(mat.cols(), mat.rows(), type);
        image.getRaster().setDataElements(0, 0, mat.cols(), mat.rows(), buffer);
        return image;
    }

    /**
     * 等待按键输入
     * @param delay 延迟时间
     * @return 按键值
     */
    private static int waitKey(int delay) {
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
