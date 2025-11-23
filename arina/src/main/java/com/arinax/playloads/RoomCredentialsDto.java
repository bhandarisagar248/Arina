package com.arinax.playloads;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomCredentialsDto {
    private String roomId;
    private String roomPw;
}
