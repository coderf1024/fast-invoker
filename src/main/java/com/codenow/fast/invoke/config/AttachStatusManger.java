package com.codenow.fast.invoke.config;

import cn.hutool.core.collection.IterUtil;
import cn.hutool.core.util.StrUtil;
import com.sun.tools.attach.VirtualMachine;
import com.sun.tools.attach.VirtualMachineDescriptor;

import java.util.List;

public class AttachStatusManger {

    private boolean status = false;

    private String attachMsg = StrUtil.EMPTY;

    private String pid;

    private static AttachStatusManger INSTANCE = new AttachStatusManger();

    public static AttachStatusManger getINSTANCE() {
        if (INSTANCE == null) {
            INSTANCE = new AttachStatusManger();
        }
        return INSTANCE;
    }

    public String getAttachMsg() {
        return attachMsg;
    }

    public void setAttachMsg(String attachMsg) {
        this.attachMsg = attachMsg;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public boolean isAttach() {
        return status;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public int getPort() {
        return 1013 + (pid.hashCode() % 1000);
    }

    public void checkStatus() {
        if (isAttach()) {
            // 检查连接状态
            List<VirtualMachineDescriptor> vms = VirtualMachine.list();
            if (IterUtil.isEmpty(vms) || vms.stream().map(VirtualMachineDescriptor::id).noneMatch(s -> s.equals(pid))) {
                status = false;
                pid = null;
                attachMsg = null;
            }
        }

    }
}
