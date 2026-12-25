package com.example.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.dto.request.BannerQueryRequest;
import com.example.secondhand.dto.request.BannerSaveRequest;
import com.example.secondhand.dto.response.BannerResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.entity.Banner;
import com.example.secondhand.entity.Notice;
import com.example.secondhand.mapper.BannerMapper;
import com.example.secondhand.service.BannerService;
import com.example.secondhand.service.UploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 轮播图业务实现类。
 */
@Service
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements BannerService {

    @Autowired
    private BannerMapper bannerMapper;
    @Autowired
    private UploadService uploadService;

    /**
     * 查询普通用户可以查看的轮播图
     *
     * @return 轮播图列表
     */
    @Override
    public List<BannerResponse> listForUser() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Banner::getId);
        return bannerMapper.selectList(wrapper)
                .stream()
                .map(BannerResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 分页查询轮播图
     *
     * @param request 查询条件
     * @return 分页轮播图数据
     */
    @Override
    public PageResponse<BannerResponse> pageForAdmin(BannerQueryRequest request) {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();

        if (request != null && StringUtils.hasText(request.getKeyword())) {
            wrapper.like(Banner::getName, request.getKeyword().trim());
        }

        wrapper.orderByAsc(Banner::getId);

        long pageNumber = request == null ? 1 : request.getPage();
        long pageSize = request == null ? 10 : request.getSize();

        Page<Banner> page = new Page<>(pageNumber, pageSize);
        IPage<Banner> result = bannerMapper.selectPage(page, wrapper);

        // 将数据库实体 records 转成前端VO
        List<BannerResponse> records = result.getRecords()
                .stream()
                .map(BannerResponse::from)
                .collect(Collectors.toList());

        return PageResponse.of(
                records,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }

    /**
     * 新增轮播图
     *
     * @param request 新增参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(BannerSaveRequest request) {
        // 参数校验
        validateRequest(request);

        // 请求参数转数据库实体
        Banner banner = new Banner();
        banner.setName(request.getName());
        banner.setImage(request.getImage());

        int affectedRows = bannerMapper.insert(banner);
        if (affectedRows != 1) {
            throw new BusinessException(500, "轮播图新增失败");
        }
    }

    /**
     * 修改轮播图
     *
     * @param id 轮播图编号
     * @param request 修改参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, BannerSaveRequest request) {
        Banner banner = requireBanner(id);
        // 参数校验
        validateRequest(request);

        // 保存修改前旧图片url
        String oldImage = banner.getImage();

        banner.setName(request.getName().trim());
        banner.setImage(request.getImage().trim());

        int affectedRows = bannerMapper.updateById(banner);
        if (affectedRows != 1) {
            throw new BusinessException(500, "轮播图修改失败");
        }

        // 关键逻辑：图片地址发生变化，删除服务器上旧图片资源
        if (StringUtils.hasText(oldImage) && !oldImage.equals(banner.getImage())) {
            uploadService.deleteByUrl(oldImage);
        }
    }

    /**
     * 删除单条轮播图
     *
     * @param id 轮播图编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Banner banner = requireBanner(id);

        int affectedRows = bannerMapper.deleteById(id);
        if (affectedRows != 1) {
            throw new BusinessException(500, "轮播图删除失败");
        }

        // 删除数据库成功之后，删除对应的图片文件
        uploadService.deleteByUrl(banner.getImage());
    }

    /**
     * 批量删除轮播图
     *
     * @param ids 轮播图编号集合
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(400, "至少选择一条轮播图");
        }

        // LinkedHashSet去重id，防止前端传重复id，保证顺序
        Set<Long> uniqueIdSet = new LinkedHashSet<>(ids);
        List<Long> uniqueIds = new ArrayList<>(uniqueIdSet);

        // 提前收集所有待删除图片url，删除数据库之后统一删图片
        List<String> imageUrls = new ArrayList<>();

        // 循环每一个id，校验轮播图都真实存在，把图片url收集起来
        for (Long id : uniqueIds) {
            Banner banner  = requireBanner(id);
            imageUrls.add(banner.getImage());
        }

        int affectedRows = bannerMapper.deleteByIds(uniqueIds);
        if (affectedRows != uniqueIds.size()) {
            throw new BusinessException(500, "轮播图批量删除失败");
        }

        // 循环删除所有图片资源
        for (String imageUrl : imageUrls) {
            uploadService.deleteByUrl(imageUrl);
        }
    }

    /**
     * 校验轮播图新增和修改参数
     *
     * @param request 轮播图请求参数
     */
    private void validateRequest(BannerSaveRequest request) {
        if (request == null) {
            throw new BusinessException(400, "轮播图参数不能为空");
        }

        // name不能为空、不能全空格
        if (!StringUtils.hasText(request.getName())) {
            throw new BusinessException(400, "轮播图名称不能为空");
        }

        // image图片地址不能为空
        if (!StringUtils.hasText(request.getImage())) {
            throw new BusinessException(400, "图片地址不能为空");
        }
    }

    /**
     * 根据编号查询轮播图，不存在时抛出异常
     *
     * @param id 轮播图编号
     * @return 轮播图实体
     */
    private Banner requireBanner(Long id) {
        // id参数合法性校验
        if (id == null || id < 0) {
            throw new BusinessException(400, "轮播图编号参数错误");
        }

        // 查询数据库
        Banner banner = bannerMapper.selectById(id);
        // 查询不到抛出404业务异常
        if (banner == null) {
            throw new BusinessException(404, "轮播图不存在");
        }

        return banner;
    }
}
