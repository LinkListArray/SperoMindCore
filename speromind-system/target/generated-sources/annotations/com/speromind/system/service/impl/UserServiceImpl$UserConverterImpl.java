package com.speromind.system.service.impl;

import com.speromind.api.dto.UserCreateDTO;
import com.speromind.api.dto.UserUpdateDTO;
import com.speromind.api.vo.UserVO;
import com.speromind.system.entity.User;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-18T17:50:29+0800",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251023-0518, environment: Java 21.0.8 (Eclipse Adoptium)"
)
public class UserServiceImpl$UserConverterImpl implements UserServiceImpl.UserConverter {

    @Override
    public User toEntity(UserCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        User user = new User();

        user.setAvatar( dto.getAvatar() );
        user.setDeptId( dto.getDeptId() );
        user.setEmail( dto.getEmail() );
        user.setNickname( dto.getNickname() );
        user.setPassword( dto.getPassword() );
        user.setPhone( dto.getPhone() );
        user.setPositionId( dto.getPositionId() );
        user.setRemark( dto.getRemark() );
        user.setSex( dto.getSex() );
        user.setStatus( dto.getStatus() );
        user.setUsername( dto.getUsername() );

        return user;
    }

    @Override
    public User toEntity(UserUpdateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        User user = new User();

        user.setId( dto.getId() );
        user.setAvatar( dto.getAvatar() );
        user.setDeptId( dto.getDeptId() );
        user.setEmail( dto.getEmail() );
        user.setNickname( dto.getNickname() );
        user.setPhone( dto.getPhone() );
        user.setPositionId( dto.getPositionId() );
        user.setRemark( dto.getRemark() );
        user.setSex( dto.getSex() );
        user.setStatus( dto.getStatus() );
        user.setUsername( dto.getUsername() );

        return user;
    }

    @Override
    public UserVO toVO(User entity) {
        if ( entity == null ) {
            return null;
        }

        UserVO userVO = new UserVO();

        userVO.setAvatar( entity.getAvatar() );
        userVO.setCreateTime( entity.getCreateTime() );
        userVO.setEmail( entity.getEmail() );
        userVO.setId( entity.getId() );
        userVO.setLastLoginTime( entity.getLastLoginTime() );
        userVO.setNickname( entity.getNickname() );
        userVO.setPhone( entity.getPhone() );
        userVO.setRemark( entity.getRemark() );
        userVO.setSex( entity.getSex() );
        userVO.setStatus( entity.getStatus() );
        userVO.setUsername( entity.getUsername() );

        return userVO;
    }
}
