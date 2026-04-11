package com.fanghs.association.util;

import java.util.List;
import java.util.Map;

public class DeptWarpper extends BaseControllerWrapper {
    public DeptWarpper(Map<String, Object> single) {
        super(single);
    }

    public DeptWarpper(List<Map<String, Object>> multi) {
        super(multi);
    }

    public DeptWarpper(Page<Map<String, Object>> page) {
        super(page);
    }

    public DeptWarpper(PageResult<Map<String, Object>> pageResult) {
        super(pageResult);
    }

    @Override
    protected void wrapTheMap(Map<String, Object> map) {
//        Integer pid = (Integer) map.get("pid");
//        if (ToolUtil.isEmpty(pid) || pid.equals(0)) {
//            map.put("pName", "--");
//        } else {
//            map.put("pName", ConstantFactory.me().getDeptName(pid));
//        }
    }
}
