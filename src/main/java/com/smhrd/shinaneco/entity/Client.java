package com.smhrd.shinaneco.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tb_client")
@Data // Getter, Setter, RequiredArgsConstructor, ToString, EqualsAndHashCode 자동 생성
@NoArgsConstructor // 기본 생성자 자동 생성
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String clientName;

    @Column(unique = true) 
    private String phoneNumber;

    @Lob 
    private String details;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkAddress> workAddresses;

    // WorkAddress 리스트 설정 시 양방향 관계를 설정하는 헬퍼 메서드 (중요)
    // Lombok이 생성하는 Setter를 오버라이드하여 사용합니다.
    public void setWorkAddresses(List<WorkAddress> workAddresses) {
        this.workAddresses = workAddresses;
        if (workAddresses != null) {
            for (WorkAddress address : workAddresses) {
                address.setClient(this); 
            }
        }
    }
}