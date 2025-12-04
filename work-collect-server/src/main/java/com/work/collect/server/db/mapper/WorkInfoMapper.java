package com.work.collect.server.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.work.collect.server.db.entity.WorkInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface WorkInfoMapper extends BaseMapper<WorkInfo> {

    @Select("SELECT * FROM work_info WHERE hash = #{hash}")
    WorkInfo findByHash(String hash);

    @Update("UPDATE work_info SET update_time = #{updateTime} WHERE id = #{id}")
    void updateUpdateTime(Long id, Long updateTime);
}
