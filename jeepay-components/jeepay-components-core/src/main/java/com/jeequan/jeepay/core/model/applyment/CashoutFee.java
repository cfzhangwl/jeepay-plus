package com.jeequan.jeepay.core.model.applyment;

import lombok.Data;

/***
* 提现手续费计算
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/3/30 9:41
*/
@Data
public class CashoutFee extends PaywayFee{

    /** 申请提现最低（低于xx不可提现）  单位： 分 */
    private Long applyLimit;

}
