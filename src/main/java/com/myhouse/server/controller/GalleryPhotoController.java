package com.myhouse.server.controller;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.GalleryPhoto;
import com.myhouse.server.mapper.GalleryPhotoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/gallery")
public class GalleryPhotoController {

    @Autowired(required = false)
    private GalleryPhotoMapper galleryPhotoMapper;

    public static final List<GalleryPhoto> mockPhotos = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        // Initial fallback seed data (14 photos/videos)
        addMockPhoto(1L, "sidewalk-night", "深夜霓虹下的人行道", LocalDateTime.of(2026, 6, 18, 22, 0), "Contax T2", "Sonnar 38mm f/2.8", "Fujifilm Superia 400", "f/2.8, 1/30s", "City Sidewalk, Night", "/assets/【哲风壁纸】人行道-城市-夜晚.png", "城市的霓虹反射在微湿的人行道上。路灯把行人的影子拉得很长。深邃的蓝色调中透着都市的孤独感。", "image", 121.4883, 31.2369);
        addMockPhoto(2L, "anime-cartoon", "卡通少女的午后遐思", LocalDateTime.of(2026, 5, 24, 15, 0), "Digital Art Studio", "Custom Brush", "RGB Digital", "300 DPI, sRGB", "Dreamy Studio", "/assets/【哲风壁纸】二次元-卡通.png", "柔和明亮的色彩描绘出一位少女静静凝视前方的状态，洋溢着二次元独有的手绘艺术风情与空气感。", "image", null, null);
        addMockPhoto(3L, "earth-stratosphere", "仰望平流层：地球边缘", LocalDateTime.of(2026, 4, 12, 10, 0), "Hasselblad 503CX", "Distagon 40mm f/4", "Kodak Ektar 100", "f/11, 1/500s", "Above the Clouds", "/assets/【哲风壁纸】云层-地球-大气层.png", "从高空俯瞰地球，淡蓝的大气层边缘与厚重的云海重叠，形成了一种无声的壮丽视角。", "image", null, null);
        addMockPhoto(4L, "mountain-pavilion", "孤山亭子与励志格言", LocalDateTime.of(2026, 3, 5, 8, 30), "Canon F-1", "FD 50mm f/1.4", "Kodak Portra 160", "f/5.6, 1/125s", "Mountain Summit", "/assets/【哲风壁纸】亭子-励志文案-山石.png", "立于山巅乱石之中的古典凉亭，旁侧印刻着励志文字，在破晓的薄雾中显示出坚毅的物理哲学意味。", "image", 118.8443, 32.0621);
        addMockPhoto(5L, "rabbit-sunset", "公路旁日落时分的小兔", LocalDateTime.of(2026, 2, 14, 17, 45), "Leica M6", "Elmarit 90mm f/2.8", "Kodak Gold 200", "f/4.0, 1/250s", "Highway Margins", "/assets/【哲风壁纸】兔子-公路-日落.png", "夕阳将公路渲染成温暖的金黄色，一只小兔在路边草丛里探出头。金色的逆光将兔毛边缘照亮成光晕。", "image", 120.1551, 30.2741);
        addMockPhoto(6L, "anime-boy", "侧影：风中伫立的少年", LocalDateTime.of(2026, 1, 20, 14, 0), "Hand-painted Sketch", "Ink Pen & Pencil", "Canson Paper", "High Contrast", "Retro Atelier", "/assets/【哲风壁纸】二次元-少年-帅.png", "简洁高对比度的铅笔勾勒线条，定格少年被微风拂过的一瞬间，呈现纯粹的日系极简画风。", "image", null, null);
        addMockPhoto(7L, "sky-silhouette", "日暮天际线与孤独剪影", LocalDateTime.of(2025, 12, 15, 17, 10), "Contax T2", "Sonnar 38mm f/2.8", "Kodak Ektar 100", "f/8.0, 1/125s", "Wasteland, Sunset", "/assets/【哲风壁纸】剪影-壁纸-天空.png", "强烈的背光让地表景物化为安静剪影。天空中残存的晚霞铺开蓝紫与橙红的色带。", "image", null, null);
        addMockPhoto(8L, "handdrawn-girl", "发丝飞扬的手绘微写", LocalDateTime.of(2025, 11, 8, 20, 0), "Digital Art Studio", "Fine Pen Preset", "Monochrome Canvas", "Ultra High Res", "Imagination Void", "/assets/【哲风壁纸】发丝-手绘少女.png", "极尽细腻的线条绘制出飞扬的发丝。少女的目光中充满迷茫与微光，是情绪主义插画的精品之作。", "image", null, null);
        addMockPhoto(9L, "flower-wall", "围墙白花：夜空与晨曦交融", LocalDateTime.of(2025, 10, 14, 5, 30), "Hasselblad 503CX", "Planar 80mm f/2.8", "Fujifilm Velvia 50", "f/4.0, 1/60s", "Garden Wall", "/assets/【哲风壁纸】围墙白花-夜空-晨曦.png", "在夜幕尚未退去、晨曦初现的极佳时段，白色的藤蔓小花在深邃天空背景前静静绽放，富有诗意意味。", "image", null, null);
        addMockPhoto(10L, "nice-night", "幽静蓝色森林之夜", LocalDateTime.of(2025, 9, 2, 23, 0), "Canon F-1", "FD 28mm f/2.8", "Kodak Portra 800", "f/2.8, 1/15s", "Deep Forest", "/assets/【哲风壁纸】图片-夜晚-好看.png", "繁星照耀下的静谧林地。冷色调的蓝雾在树干之间弥漫，这是一场逃离现实的夏夜好梦。", "image", null, null);
        addMockPhoto(11L, "spruce-snow", "云杉林与飘落的大雪", LocalDateTime.of(2026, 1, 5, 9, 0), "RED V-Raptor", "Cine Lens 50mm", "8K Digital Video", "24 fps, shutter 180°", "Spruce Forest", "/assets/【哲风壁纸】mc-下雪-云杉树.mp4", "三维像素风的云杉林下，鹅毛大雪静静飘落，营造出极度催眠与安详的冬日雪景意境。", "video", null, null);
        addMockPhoto(12L, "anime-girl-video", "月色窗边的动漫女孩", LocalDateTime.of(2026, 3, 20, 21, 30), "Animate Presets", "Digital Camera", "MP4 Video stream", "60 fps, Full HD", "Bedroom Window", "/assets/【哲风壁纸】二次元-动漫女孩.mp4", "月光透过窗帘洒进房间。女孩安静地靠在床边，微风轻轻掀起发梢。这是一个适合白日梦的动态切片。", "video", null, null);
        addMockPhoto(13L, "island-branches", "海岛树梢与微风", LocalDateTime.of(2025, 8, 20, 14, 0), "Sony FX3", "24-70mm GM II", "S-Log3 Video", "120 fps Slow Motion", "Tropical Island", "/assets/【哲风壁纸】户外-树枝-海岛.mp4", "热带海岛海岸线上，被海风摇曳的椰子树枝和绿叶，背景是波光粼粼的蔚蓝海面。", "video", null, null);
        addMockPhoto(14L, "sakura-fall", "古风庭院与樱花落雨", LocalDateTime.of(2026, 4, 18, 15, 0), "RED V-Raptor", "Cine Lens 85mm", "Ultra HD Raw", "60 fps, f/1.8", "Kyoto Temple", "/assets/【哲风壁纸】樱花-樱花飘落.mp4", "古老的寺庙庭院中，满树樱花在微风中飞舞，化作一片片粉色的樱花雨，带有一种禅意与逝去之美。", "video", null, null);
    }

    private static void addMockPhoto(Long id, String slug, String title, LocalDateTime date, String camera, String lens, String filmStock, String settings, String location, String src, String description, String type, Double longitude, Double latitude) {
        GalleryPhoto p = new GalleryPhoto();
        p.setId(id);
        p.setSlug(slug);
        p.setTitle(title);
        p.setDate(date);
        p.setCamera(camera);
        p.setLens(lens);
        p.setFilmStock(filmStock);
        p.setSettings(settings);
        p.setLocation(location);
        p.setSrc(src);
        p.setDescription(description);
        p.setType(type);
        p.setCreateTime(LocalDateTime.now());
        p.setUpdateTime(LocalDateTime.now());
        mockPhotos.add(p);
    }

    // Get photo list (anonymous access allowed)
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && galleryPhotoMapper != null) {
            try {
                List<GalleryPhoto> list = galleryPhotoMapper.selectList(new QueryWrapper<GalleryPhoto>().orderByDesc("date"));
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Database gallery query failed, falling back to mock list. " + e.getMessage());
            }
        }
        return SaResult.data(mockPhotos);
    }

    // Get photo detail by ID or Slug (anonymous access allowed)
    @GetMapping("/detail/{idOrSlug}")
    public SaResult detail(@PathVariable String idOrSlug) {
        if (MyBatisPlusConfig.isDbAvailable() && galleryPhotoMapper != null) {
            try {
                GalleryPhoto photo = null;
                try {
                    Long id = Long.parseLong(idOrSlug);
                    photo = galleryPhotoMapper.selectById(id);
                } catch (NumberFormatException e) {
                    // ignore
                }
                if (photo == null) {
                    photo = galleryPhotoMapper.selectOne(new QueryWrapper<GalleryPhoto>().eq("slug", idOrSlug));
                }
                if (photo != null) {
                    return SaResult.data(photo);
                }
            } catch (Exception e) {
                System.err.println("Database gallery detail query failed, checking mock list. " + e.getMessage());
            }
        }
        Optional<GalleryPhoto> opt = mockPhotos.stream()
                .filter(p -> idOrSlug.equals(p.getSlug()) || idOrSlug.equals(String.valueOf(p.getId())))
                .findFirst();
        if (opt.isPresent()) {
            return SaResult.data(opt.get());
        }
        return SaResult.error("未找到指定的影像记录");
    }

    // Create photo (needs authentication)
    @PostMapping("/create")
    public SaResult create(@RequestBody GalleryPhoto photo) {
        photo.setCreateTime(LocalDateTime.now());
        photo.setUpdateTime(LocalDateTime.now());
        if (photo.getDate() == null) {
            photo.setDate(LocalDateTime.now());
        }
        if (photo.getSlug() == null || photo.getSlug().trim().isEmpty()) {
            photo.setSlug("photo-" + System.currentTimeMillis());
        }
        if (photo.getFootprintType() == null || photo.getFootprintType().trim().isEmpty()) {
            photo.setFootprintType("photo");
        }

        if (MyBatisPlusConfig.isDbAvailable() && galleryPhotoMapper != null) {
            try {
                Long existingCount = galleryPhotoMapper.selectCount(new QueryWrapper<GalleryPhoto>().eq("slug", photo.getSlug()));
                if (existingCount > 0) {
                    photo.setSlug(photo.getSlug() + "-" + (int)(Math.random() * 1000));
                }
                galleryPhotoMapper.insert(photo);
                return SaResult.data(photo).setMsg("照片已添加（数据库）");
            } catch (Exception e) {
                System.err.println("Database save gallery photo failed, falling back to mock memory. " + e.getMessage());
            }
        }

        photo.setId(idGenerator.incrementAndGet());
        mockPhotos.add(photo);
        return SaResult.data(photo).setMsg("照片已添加（内存临时）");
    }

    // Update photo (needs authentication)
    @PutMapping("/update")
    public SaResult update(@RequestBody GalleryPhoto photo) {
        photo.setUpdateTime(LocalDateTime.now());
        if (photo.getDate() == null) {
            photo.setDate(LocalDateTime.now());
        }

        if (MyBatisPlusConfig.isDbAvailable() && galleryPhotoMapper != null && photo.getId() != null && photo.getId() > 0) {
            try {
                int rows = galleryPhotoMapper.updateById(photo);
                if (rows > 0) {
                    return SaResult.data(photo).setMsg("照片已更新（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database update gallery photo failed, falling back to mock. " + e.getMessage());
            }
        }

        Optional<GalleryPhoto> opt = mockPhotos.stream().filter(p -> p.getId().equals(photo.getId())).findFirst();
        if (opt.isPresent()) {
            GalleryPhoto target = opt.get();
            target.setTitle(photo.getTitle());
            target.setSlug(photo.getSlug());
            target.setDate(photo.getDate());
            target.setCamera(photo.getCamera());
            target.setLens(photo.getLens());
            target.setFilmStock(photo.getFilmStock());
            target.setSettings(photo.getSettings());
            target.setLocation(photo.getLocation());
            target.setSrc(photo.getSrc());
            target.setDescription(photo.getDescription());
            target.setType(photo.getType());
            target.setLongitude(photo.getLongitude());
            target.setLatitude(photo.getLatitude());
            target.setFootprintType(photo.getFootprintType());
            target.setUpdateTime(LocalDateTime.now());
            return SaResult.data(target).setMsg("照片已更新（内存）");
        }
        return SaResult.error("未找到指定的影像记录");
    }

    // Delete photo (needs authentication)
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && galleryPhotoMapper != null) {
            try {
                int rows = galleryPhotoMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("照片已删除（数据库）");
                }
            } catch (Exception e) {
                System.err.println("Database delete gallery photo failed, falling back to mock. " + e.getMessage());
            }
        }

        boolean removed = mockPhotos.removeIf(p -> p.getId().equals(id));
        if (removed) {
            return SaResult.ok("照片已删除（内存）");
        }
        return SaResult.error("未找到指定的影像记录");
    }
}
