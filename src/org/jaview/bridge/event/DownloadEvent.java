package org.jaview.bridge.event;

/**
 * 下载任务事件数据
 */
public class DownloadEvent {
    public String url;
    public String suggestedFileName;
    public long contentLength;
    public String mimeType;

    public DownloadEvent(String url, String suggestedFileName, long contentLength, String mimeType) {
        this.url = url;
        this.suggestedFileName = suggestedFileName;
        this.contentLength = contentLength;
        this.mimeType = mimeType;
    }

    @Override
    public String toString() {
        return "DownloadEvent{" +
                "url='" + url + '\'' +
                ", file='" + suggestedFileName + '\'' +
                ", size=" + contentLength +
                '}';
    }
}