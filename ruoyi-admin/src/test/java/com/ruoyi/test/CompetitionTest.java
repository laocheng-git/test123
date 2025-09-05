package com.ruoyi.test;

import com.ruoyi.competition.domain.BizCompetitionDatasetInfo;
import com.ruoyi.competition.repository.CompetitionDatasetInfoRepository;
import com.ruoyi.competition.service.IBizCompetitionApplyService;
import com.ruoyi.competition.service.ICompetitionSynStatusService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@Slf4j
@SpringBootTest
public class CompetitionTest {

    @Autowired
    private ICompetitionSynStatusService competitionSynStatusService;

    @Autowired
    private IBizCompetitionApplyService bizCompetitionApplyService;
    @Resource
    private CompetitionDatasetInfoRepository competitionDatasetInfoRepository;

//    @Test
//    public void synStatus()
//    {
//        competitionSynStatusService.autoPublishResult(101L);
//    }

  /*  public static void main(String[] args) {

        Double aDouble = DoubleUtils.randomScale2Value(80, 100);
        System.out.println(aDouble);
    }*/

    @Test
    public void synStatusById()
    {
//        bizCompetitionApplyService.testPassIncre(47L);
    }

    @Test
    public void downloadFileFromMinIO() {
        Long competitionId = 107L;
        String dirPath = "D:/Program Files/Desktop\\13x/";
        log.info("---------------------->>>> 3、处理标准集结果 ---------------------->>>>");
        BizCompetitionDatasetInfo useDatasetInfo = competitionDatasetInfoRepository.getUseDatasetInfo(competitionId);
        String fileName = useDatasetInfo.getFileName();
        String fileUrl = useDatasetInfo.getOssUrl();
        File file = null;
        try {
            // 创建 URL 对象
            URL url = new URL(fileUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // 设置请求方法为 GET
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);  // 设置连接超时
            connection.setReadTimeout(5000);  // 设置读取超时

            // 连接到 URL
            connection.connect();
            file = new File(dirPath + fileName);
            // 获取文件内容的输入流
            InputStream inputStream = connection.getInputStream();
            FileOutputStream outputStream = new FileOutputStream(file);

            // 读取字节并写入本地文件
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            // 关闭流
            inputStream.close();
            outputStream.close();

            log.info("File downloaded to: " + dirPath + fileName);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
