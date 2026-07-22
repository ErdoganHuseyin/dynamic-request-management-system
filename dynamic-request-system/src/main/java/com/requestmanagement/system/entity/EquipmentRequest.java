                        package com.requestmanagement.system.entity;

                        import com.requestmanagement.system.entity.enums.CostCategory;
                        import com.requestmanagement.system.entity.enums.ItemType;
                        import jakarta.persistence.*;
                        import jakarta.validation.constraints.NotBlank;
                        import jakarta.validation.constraints.NotNull;
                        import lombok.AllArgsConstructor;
                        import lombok.Getter;
                        import lombok.NoArgsConstructor;
                        import lombok.Setter;

                        @Entity
                        @Table(name = "equipment_requests")
                        @DiscriminatorValue("EQUIPMENT")
                        @Getter
                        @Setter
                        @AllArgsConstructor
                        @NoArgsConstructor
                        public class EquipmentRequest extends Request{

                            @NotNull
                            @Enumerated(EnumType.STRING)
                            @Column(name = "item_type",nullable = false,length = 30)
                            private ItemType itemType;


                            @Enumerated(EnumType.STRING)
                            @Column(name = "cost_category",nullable = false,length = 10)
                            private CostCategory costCategory;

                            @NotBlank
                            @Column(nullable = false,length = 500)
                            private String reason;
                        }
