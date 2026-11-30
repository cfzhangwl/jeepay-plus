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
package com.jeequan.jeepay.mch.ctrl.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.SysDict;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.SysDictService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统字典表管理类
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2023-09-26 09:15
 */
@Slf4j
@RestController
@RequestMapping("/api/sysDict")
public class SysDictController extends CommonCtrl {

	@Autowired private SysDictService sysDictService;

	/**
	 * @Author: zx
	 * @Description: 查询 字典类型下的全部字典数据，不包含字典类型本身
	 * @Date: 2023-09-26 09:15
	 */
	@GetMapping("/list/{dictType}")
	public ApiRes listByDictType(@PathVariable ("dictType") String dictType) {

		LambdaQueryWrapper<SysDict> queryWrapper = SysDict.gw()
				.select(SysDict::getDictName, SysDict::getDictValue, SysDict::getDictType)
				.eq(SysDict::getDictType, dictType)
				.isNotNull(SysDict::getDictValue)
				.eq(SysDict::getState, CS.YES)
				.orderByAsc(SysDict::getDictSort)
				.orderByDesc(SysDict::getCreatedAt);

		return ApiRes.ok(sysDictService.list(queryWrapper));
	}

}
