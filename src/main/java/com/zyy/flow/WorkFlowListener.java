package com.zyy.flow;

import org.apache.commons.exec.ExecuteException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 工作流事件监听器
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/30
 */
public interface WorkFlowListener {
    public void workFlowStarted();
    public void workFlowCompleted(Map<String, List<String>> resultMap);
    public void workFlowException(Exception e);
    public void workFlowAbandon();
    public void moduleRunning(WorkModule module);
    public void moduleCompleted(WorkModule module);
    public void moduleFailed(WorkModule module, ExecuteException e);
    public void moduleException(WorkModule module, IOException e);
    public void batchFlowStarted();
}
