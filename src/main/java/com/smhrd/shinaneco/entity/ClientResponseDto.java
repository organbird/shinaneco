package com.smhrd.shinaneco.entity;

import java.util.List;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientResponseDto {
    private Long id;
    private String name;
    private String phone;
    private List<String> addresses;

    public static ClientResponseDto fromEntity(Client client) {
        List<String> addressList = client.getWorkAddresses().stream()
                .map(WorkAddress::getAddress)
                .collect(Collectors.toList());

        return new ClientResponseDto(
            client.getId(),
            client.getClientName(),
            client.getPhoneNumber(),
            addressList
        );
    }
}
