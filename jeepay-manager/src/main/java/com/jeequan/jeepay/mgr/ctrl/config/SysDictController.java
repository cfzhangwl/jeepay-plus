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
package com.jeequan.jeepay.mgr.ctrl.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.SysUser;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.SysDict;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.SysDictService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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

	/**
	 * @Author: zx
	 * @Description: 列表
	 * @Date: 2023-09-26 09:15
	 */
	@PreAuthorize("hasAuthority('ENT_SYS_DICT_LIST')")
	@GetMapping
	public ApiRes list() {
		SysDict sysDict = getObject(SysDict.class);

		String selectType = getValStringRequired("selectType");

		LambdaQueryWrapper<SysDict> queryWrapper = SysDict.gw()
				.like(StringUtils.isNotBlank(sysDict.getDictName()), SysDict::getDictName, sysDict.getDictName())
				.eq(StringUtils.isNotBlank(sysDict.getDictType()), SysDict::getDictType, sysDict.getDictType())
				.eq(sysDict.getState() != null, SysDict::getState, sysDict.getState())
				.orderByAsc(SysDict::getDictSort)
				.orderByDesc(SysDict::getCreatedAt);

		if ("dictValue".equals(selectType)) {
			queryWrapper.eq(SysDict::getDictType, getValStringRequired("dictType"));
			queryWrapper.isNotNull(SysDict::getDictValue);
		}else {
			queryWrapper.isNull(SysDict::getDictValue);
		}

		IPage<SysDict> pages = sysDictService.page(getIPage(), queryWrapper);

		return ApiRes.page(pages);
	}

	/**
	 * @Author: zx
	 * @Description: 详情
	 * @Date: 2023-09-26 09:15
	 */
	@PreAuthorize("hasAuthority('ENT_SYS_DICT_VIEW')")
	@GetMapping("{dictId}")
	public ApiRes detail(@PathVariable ("dictId") Long dictId) {
		return ApiRes.ok(sysDictService.getById(dictId));
	}

	/**
	 * @Author: zx
	 * @Description: 新增
	 * @Date: 2023-09-26 09:15
	 */
	@PreAuthorize("hasAuthority('ENT_SYS_DICT_ADD')")
	@PostMapping
	public ApiRes add() {

		SysDict sysDict = getObject(SysDict.class);

		SysUser sysUser = getCurrentUser().getSysUser();
		sysDict.setCreatedUid(sysUser.getSysUserId());
		sysDict.setCreatedBy(sysUser.getRealname());

		if (sysDictService.count(SysDict.gw().eq(SysDict::getDictType, sysDict.getDictType())) >0) {
			return ApiRes.customFail("字典类型重复");
		}

		// 字典类型  value为空
		sysDict.setDictValue(null);

		boolean saveResult = sysDictService.save(sysDict);
		if(!saveResult) {
			return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
		}

		return ApiRes.ok();
	}

	/**
	 * @Author: zx
	 * @Description: 新增 字典类型下的 子数据
	 * @Date: 2023-09-26 09:15
	 */
	@PreAuthorize("hasAuthority('ENT_SYS_DICT_ADD')")
	@PostMapping("/addSubDict")
	public ApiRes addSubDict() {

		SysDict sysDict = getObject(SysDict.class);

		SysUser sysUser = getCurrentUser().getSysUser();
		sysDict.setCreatedUid(sysUser.getSysUserId());
		sysDict.setCreatedBy(sysUser.getRealname());

		if (sysDictService.count(SysDict.gw().eq(SysDict::getDictType, sysDict.getDictType()).eq(SysDict::getDictValue, sysDict.getDictValue())) >0) {
			return ApiRes.customFail("字典键值重复");
		}

		boolean saveResult = sysDictService.save(sysDict);
		if(!saveResult) {
			return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
		}

		return ApiRes.ok();
	}

	/**
	 * @Author: zx
	 * @Description: 更新
	 * @Date: 2023-09-26 09:15
	 */
	@PreAuthorize("hasAuthority('ENT_SYS_DICT_EDIT')")
	@PutMapping("/{recordId}")
	public ApiRes update(@PathVariable("recordId") Long recordId) {

		SysDict sysDict = getObject(SysDict.class);
		sysDict.setDictId(recordId);

		sysDictService.updateDict(sysDict);
		return ApiRes.ok();
	}

	/**
	 * @Author: zx
	 * @Description: 删除
	 * @Date: 2023-09-26 09:15
	 */
	@PreAuthorize("hasAuthority('ENT_SYS_DICT_DEL')")
	@DeleteMapping("/{recordId}")
	public ApiRes delete(@PathVariable("recordId") String recordId) {
		sysDictService.removeDict(recordId);
		return ApiRes.ok();
	}

}
