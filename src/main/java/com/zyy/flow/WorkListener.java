package com.zyy.flow;

import org.apache.commons.exec.ExecuteException;

import java.io.IOException;

/**
 * 工作流运行事件监听器
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/29
 */
public interface WorkListener {
    public void workComplement(WorkModule module);
    public void workFailed(WorkModule module, ExecuteException e);
    public void workException(WorkModule module, IOException e);
}
