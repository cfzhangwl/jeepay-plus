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
package com.jeequan.jeepay.mch.ctrl.store;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.DBApiMapConfig;
import com.jeequan.jeepay.db.entity.MchInfo;
import com.jeequan.jeepay.db.entity.MchStore;
import com.jeequan.jeepay.db.entity.SysUserMchStoreRela;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchInfoService;
import com.jeequan.jeepay.service.impl.MchStoreService;
import com.jeequan.jeepay.service.impl.SysUserMchStoreRelaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商户门店管理
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2021/12/29 9:52
 */
@RestController
@RequestMapping("/api/mchStore")
public class MchStoreController extends CommonCtrl {

    @Autowired private MchStoreService mchStoreService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private SysUserMchStoreRelaService sysUserMchStoreRelaService;

    /**
     * @author: xiaoyu
     * @date: 2021/12/29 9:53
     * @describe: 门店列表查询
     */
    @GetMapping
    @PreAuthorize("hasAuthority('ENT_MCH_STORE_LIST')")
    public ApiRes list() {
        MchStore mchStore = getObject(MchStore.class);
        LambdaQueryWrapper<MchStore> wrapper = MchStore.gw();
        mchStore.setMchNo(getCurrentMchNo());

        // 门店条件
        List<Long> storeIdList = getCurrentUser().getStoreIdList();
        if (CollectionUtil.isNotEmpty(storeIdList)) {
            wrapper.in(MchStore::getStoreId, storeIdList);
        }

        IPage mchStoreList = mchStoreService.listByPage(getIPage(true), mchStore, wrapper, getReqParamJSON());
        return ApiRes.page(mchStoreList);
    }

    /**
     * @author: xiaoyu
     * @date: 2021/12/29 9:59
     * @describe: 新建门店
     */
    @MethodLog(remark = "新建门店")
    @PostMapping
    @PreAuthorize("hasAuthority('ENT_MCH_STORE_ADD')")
    public ApiRes add() {
        MchInfo mchInfo = mchInfoService.getById(getCurrentMchNo());
        MchStore mchStore = getObject(MchStore.class);
        if (mchStore.getAreaCode() == null) {
            throw new BizException("请选择省市区");
        }
        mchStore.setMchNo(getCurrentMchNo());
        // 初始为非默认门店
        mchStore.setDefaultFlag(CS.NO);
        mchStore.setAgentNo(mchInfo.getAgentNo());
        mchStore.setTopAgentNo(mchInfo.getTopAgentNo());
        mchStore.setIsvNo(mchInfo.getIsvNo());
        boolean result = mchStoreService.save(mchStore);
        if (!result) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }
        return ApiRes.ok();
    }

    /**
     * @author: xiaoyu
     * @date: 2021/12/29 9:59
     * @describe: 门店详情
     */
    @GetMapping("/{recordId}")
    @PreAuthorize("hasAnyAuthority('ENT_MCH_STORE_VIEW', 'ENT_MCH_STORE_EDIT')")
    public ApiRes detail(@PathVariable("recordId") Long recordId) {

        MchStore mchStore = mchStoreService.getById(recordId);
        if (mchStore == null || !mchStore.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        return ApiRes.ok(mchStore);
    }

    /**
     * @author: xiaoyu
     * @date: 2021/12/29 10:00
     * @describe: 更新门店
     */
    @MethodLog(remark = "更新门店")
    @PutMapping("/{recordId}")
    @PreAuthorize("hasAnyAuthority('ENT_MCH_STORE_EDIT', 'ENT_MCH_STORE_APP_DIS')")
    public ApiRes update(@PathVariable("recordId") Long recordId) {

        MchStore mchStore = getObject(MchStore.class);
        mchStore.setStoreId(recordId);
        mchStore.setMchNo(null);
        mchStore.setAgentNo(null);
        mchStore.setTopAgentNo(null);
        mchStore.setCreatedAt(null);
        mchStore.setUpdatedAt(null);
        MchStore dbRecord = mchStoreService.getById(recordId);
        if (!dbRecord.getMchNo().equals(getCurrentMchNo())) {
            throw new BizException("无权操作！");
        }

        // 如果修改当前为默认
        if (mchStore.getDefaultFlag() != null && mchStore.getDefaultFlag() == CS.YES) {
            mchStoreService.updateAllDefaultFlag(getCurrentMchNo());
        }else {
            mchStore.setDefaultFlag(null);
        }

        boolean result = mchStoreService.updateById(mchStore);
        if (!result) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }
        return ApiRes.ok();
    }

    /**
     * @date: 2024/07/08 17:26
     * @describe: 更改默认门店
     */
    @MethodLog(remark = "更改默认门店")
    @PutMapping("/changeDefault/{recordId}")
    @PreAuthorize("hasAnyAuthority('ENT_MCH_STORE_DEFAULT')")
    public ApiRes updateDefault(@PathVariable("recordId") Long recordId) {

        MchStore dbRecord = mchStoreService.getById(recordId);
        if (!dbRecord.getMchNo().equals(getCurrentMchNo())) {
            throw new BizException("无权操作！");
        }

        mchStoreService.updateDefaultFlagByMchNo(getCurrentMchNo(), recordId);
        return ApiRes.ok();

    }

    /**
     * @author: xiaoyu
     * @date: 2021/12/29 10:05
     * @describe: 删除门店
     */
    @MethodLog(remark = "删除门店")
    @DeleteMapping("/{recordId}")
    @PreAuthorize("hasAuthority('ENT_MCH_STORE_DELETE')")
    public ApiRes delete(@PathVariable("recordId") Long recordId) {
        MchStore mchStore = mchStoreService.getById(recordId);

        if (!mchStore.getMchNo().equals(getCurrentMchNo())) {
            throw new BizException("无权操作！");
        }
        if (mchStore.getDefaultFlag() == CS.YES) {
            throw new BizException("默认门店无法删除！");
        }

        mchStoreService.deleteStore(recordId, false);
        return ApiRes.ok();
    }



    /**
     * @author: terrfly
     * @date: 2022/11/30 10:41
     * @describe: 经纬度转换为areacode
     */
    @GetMapping("/location2areacode")
    @PreAuthorize("hasAuthority('ENT_MCH_STORE_MAP')")
    public ApiRes location2areacode() {
        try {
            // 经纬度 逗号分隔
            String location = getValStringRequired("location");

            DBApiMapConfig apiMapConfig = sysConfigService.getDBApiMapConfig();

            String result = HttpUtil.get("https://restapi.amap.com/v3/geocode/regeo?key="+apiMapConfig.getApiMapWebServiceKey()+"&location=" + location);

            JSONObject resObject = JSONObject.parseObject(result);

            String areacode = resObject.getJSONObject("regeocode").getJSONObject("addressComponent").getString("adcode");

            JSONObject resJSON = new JSONObject();
            resJSON.put("areacode", areacode);
            return ApiRes.ok(resJSON);

        } catch (Exception e) {
            logger.error("经纬度转换为areacode异常", e);
            return ApiRes.ok(new JSONObject());
        }

    }




    /**
     * @author: xiaoyu
     * @date: 2022/2/19 10:41
     * @describe: 获取地图配置参数
     */
    @GetMapping("/mapConfig")
    @PreAuthorize("hasAuthority('ENT_MCH_STORE_MAP')")
    public ApiRes getMapConfig() {
        DBApiMapConfig apiMapConfig = sysConfigService.getDBApiMapConfig();
        return ApiRes.ok(apiMapConfig);
    }

    /**
     * @author: xiaoyu
     * @date: 2021/12/29 9:53
     * @describe: 门店列表查询
     */
    @GetMapping("/bindStoreList")
    @PreAuthorize("hasAuthority('ENT_MCH_STORE_LIST')")
    public ApiRes bindStoreList() {
        JSONObject paramJSON = getReqParamJSON();

        MchStore mchStore = getObject(MchStore.class);
        LambdaQueryWrapper<MchStore> wrapper = MchStore.gw();
        mchStore.setMchNo(getCurrentMchNo());

        // 门店条件
        List<Long> storeIdList = getCurrentUser().getStoreIdList();
        if (CollectionUtil.isNotEmpty(storeIdList)) {
            wrapper.in(MchStore::getStoreId, storeIdList);
        }

        IPage<MchStore> mchStoreList = mchStoreService.getBindStoreList(getIPage(true), mchStore, wrapper, paramJSON);

        return ApiRes.page(mchStoreList);
    }


    /** 查询已绑定集合 */
    @GetMapping("/userStoreRelas")
    @PreAuthorize("hasAuthority('ENT_MCH_STORE_LIST')")
    public ApiRes userStoreRelas() {

        LambdaQueryWrapper<SysUserMchStoreRela> queryWrapper = SysUserMchStoreRela.gw();
        queryWrapper.eq(SysUserMchStoreRela::getSysUserId, getValLongRequired("sysUserId"));

        IPage pages = sysUserMchStoreRelaService.page(getIPage(true), queryWrapper);
        return ApiRes.page(pages);
    }


}
