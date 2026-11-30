/*
 * Copyright (c) 2021-2031, 河北计全科技有限公司 (https://www.jeequan.com & jeequan@126.com).
 * <p>
 * Licensed under the GNU LESSER GENERAL PUBLIC LICENSE 3.0;
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.gnu.org/licenses/lgpl.html
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jeequan.jeepay.pay.ctrl.channel.alipay.service;

import com.jeequan.jeepay.db.entity.MchStoreDevice;
import com.jeequan.jeepay.pay.ctrl.channel.alipay.model.response.AlipaySpiCashierBatchQueryResponse;
import com.jeequan.jeepay.pay.ctrl.channel.alipay.model.response.AlipaySpiCashierQueryResponse;
import com.jeequan.jeepay.pay.ctrl.channel.alipay.model.response.AlipaySpiCashierSignResponse;
import com.jeequan.jeepay.pay.ctrl.channel.alipay.model.response.AlipaySpiCashierUnSignResponse;
import com.jeequan.jeepay.pay.ctrl.payorder.AbstractPayOrderController;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 支付宝如意spi接口：收银员操作
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2021-04-27 15:50
 */
@Slf4j
@Service
public class AlipaySpiRuyiCashierService extends AbstractPayOrderController {

	/** 收银员签到  **/
	public AlipaySpiCashierSignResponse cashierSign(MchStoreDevice mchStoreDevice) {
		String cashierId = getValString("cashier_id");

		AlipaySpiCashierSignResponse response = new AlipaySpiCashierSignResponse();
		response.setStatus("1");

		return response;
	}

	/** 收银员签退  **/
	public AlipaySpiCashierUnSignResponse cashierUnsign(MchStoreDevice mchStoreDevice) {
		String cashierId = getValString("cashier_id");

		AlipaySpiCashierUnSignResponse response = new AlipaySpiCashierUnSignResponse();
		response.setStatus("1");

		return response;
	}

	/** 查询收银员列表  **/
	public AlipaySpiCashierBatchQueryResponse batchQuery(MchStoreDevice mchStoreDevice) {
		AlipaySpiCashierBatchQueryResponse response = new AlipaySpiCashierBatchQueryResponse();

		/*List<AlipaySpiCashierBatchQueryResponse.Cashier> cashierList = new ArrayList<>();

		AlipaySpiCashierBatchQueryResponse.Cashier cashier = new AlipaySpiCashierBatchQueryResponse.Cashier();
		cashier.setCashierId("1001");
		cashier.setCashierName("计全科技收银员1");
		cashierList.add(cashier);

		response.setCashierList(cashierList);*/

		return response;
	}

	/** 查询收银员状态  **/
	public AlipaySpiCashierQueryResponse cashierQuery(MchStoreDevice mchStoreDevice) {
		AlipaySpiCashierQueryResponse response = new AlipaySpiCashierQueryResponse();
		response.setStatus("0");
		response.setCashierId("0");

		return response;
	}

}
