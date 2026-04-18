package com.harry.webcustomer.config;

import com.harry.webcustomer.entity.Customer;
import com.harry.webcustomer.repository.CustomerRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedCustomers(CustomerRepository customerRepository) {
        return args -> {
            List<Customer> presets = List.of(
                    buildCustomer("林清源", "13800138001", "linqy@aurora.com", "Aurora Labs", "VIP", "重点合作客户，沟通效率高，适合长期维护。"),
                    buildCustomer("周若曦", "13900139002", "zhouxx@nebula.com", "Nebula Studio", "A", "近期有明确采购意向，需要跟进报价。"),
                    buildCustomer("陈柏年", "13700137003", "chenbn@peakai.com", "PeakAI", "B", "初次接触，重视产品演示和售后说明。"),
                    buildCustomer("沈听雨", "13600136004", "shen.ty@northlink.com", "NorthLink", "A", "负责北方区域采购，关注交付稳定性。"),
                    buildCustomer("宋嘉航", "13500135005", "songjh@atlas.ai", "Atlas AI", "VIP", "年度合作机会大，建议优先维护。"),
                    buildCustomer("许知远", "13400134006", "xuzhiyuan@lumina.com", "Lumina Tech", "B", "需求还在调研阶段，需要持续跟进。"),
                    buildCustomer("顾漫宁", "13300133007", "gumn@horizondata.com", "Horizon Data", "A", "对可视化展示比较敏感，演示材料要精致。"),
                    buildCustomer("乔以安", "13200132008", "qiaoan@evocloud.com", "EvoCloud", "C", "当前预算有限，但有长期转化可能。"),
                    buildCustomer("郑修齐", "13100131009", "zhxq@clearpeak.com", "ClearPeak", "B", "需要先完成内部评估再决定下一步合作。"),
                    buildCustomer("阮知禾", "13000130010", "ruanzh@meridianlab.com", "Meridian Lab", "A", "比较重视售后响应速度和数据安全。"),
                    buildCustomer("唐礼轩", "13800138011", "tanglx@zenflow.com", "ZenFlow", "VIP", "高价值客户，近期有二次采购需求。"),
                    buildCustomer("陆星野", "13900139012", "luxy@pulsebio.com", "PulseBio", "B", "来自展会渠道，需要补充行业案例。"),
                    buildCustomer("姜雨澄", "13700137013", "jiangyc@silvergrid.com", "SilverGrid", "A", "希望后续能安排一次深度产品讲解。"),
                    buildCustomer("韩初夏", "13600136014", "hcx@navisys.com", "NaviSys", "C", "处于初步接触阶段，先建立联系为主。"),
                    buildCustomer("余书白", "13500135015", "yusb@veritex.com", "Veritex", "B", "重视价格比较，适合后续发送报价方案。"),
                    buildCustomer("邵景行", "13400134016", "shaojx@vortexai.com", "Vortex AI", "A", "数据团队负责人，对接口兼容性很在意。"),
                    buildCustomer("苏映真", "13300133017", "suyz@honeycore.com", "HoneyCore", "VIP", "关系维护良好，适合争取转介绍机会。"),
                    buildCustomer("莫予川", "13200132018", "moyc@cloudforge.com", "CloudForge", "B", "偏理性决策型，需要更多对比材料。"),
                    buildCustomer("何静姝", "13100131019", "hejs@novaedge.com", "NovaEdge", "A", "期待更完整的项目案例和上线流程说明。"),
                    buildCustomer("姜赫然", "13000130020", "jianghr@auricsoft.com", "AuricSoft", "C", "只了解过基础功能，后续需继续教育市场。"),
                    buildCustomer("顾明泽", "13800138021", "gumz@skylab.com", "SkyLab", "B", "当前需求不急，但采购方向明确。"),
                    buildCustomer("闻雪乔", "13900139022", "wenxq@deepanchor.com", "DeepAnchor", "A", "希望优先试用，适合安排阶段性跟进。"),
                    buildCustomer("唐温言", "13700137023", "tangwy@radiantdata.com", "Radiant Data", "VIP", "合作黏性高，是重点留存对象。"),
                    buildCustomer("陆南汐", "13600136024", "lunanxi@oceanmind.com", "OceanMind", "B", "对技术细节关注高，需要专业化说明。"),
                    buildCustomer("周承霖", "13500135025", "zhoucl@moonbyte.com", "MoonByte", "A", "负责人反馈积极，后续签约概率较高。"),
                    buildCustomer("江知暖", "13400134026", "jiangzn@vertexlab.com", "Vertex Lab", "C", "还在内部走流程，短期推进空间一般。"),
                    buildCustomer("叶清晏", "13300133027", "yeqy@harbortech.com", "Harbor Tech", "B", "来自老客户推荐，需要建立信任。"),
                    buildCustomer("顾言川", "13200132028", "guyc@matrixworks.com", "MatrixWorks", "A", "偏看重系统稳定性和历史案例。"),
                    buildCustomer("林晚舟", "13100131029", "linwz@brightmesh.com", "BrightMesh", "VIP", "高意向客户，近期建议安排重点回访。"),
                    buildCustomer("贺时安", "13000130030", "hesa@futureport.com", "FuturePort", "B", "已进入比选阶段，需要补齐优势对比。")
            );

            for (Customer customer : presets) {
                if (!customerRepository.existsByEmail(customer.getEmail())) {
                    customerRepository.save(customer);
                }
            }
        };
    }

    private Customer buildCustomer(String name, String phone, String email, String company, String level, String remark) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setCompany(company);
        customer.setLevel(level);
        customer.setRemark(remark);
        return customer;
    }
}
