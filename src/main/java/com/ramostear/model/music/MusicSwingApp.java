package com.ramostear.model.music;

/**
 * 手动整理music
 */
public class MusicSwingApp {
    public static void main(String[] args) {
//        //1.文件夹路径
//        //2.查询有没有tag
//        //3.遍历文件夹插入数据库同时移动文件到指定文件夹
//        JdbcHelper.init("jdbc:mysql://localhost:3306/lansharing?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", "root", "root");
//        try {
////            List<Map<String, Object>> mapList = JdbcHelper.query("select * from music_tag");
//
//            String path = "E:\\音乐\\04合集\\郑源经典歌曲MV大合集";
//            String musicPath = "C:/work/musics/";
//
//            MusicTag musicTag = new MusicTag();
//            path = path.replace("\\", "/");
//            musicTag.setTagName(path.split("/")[path.split("/").length - 1]);
//            musicTag.setCreateTime(new Date());
//            Long tagId = JdbcHelper.insert(musicTag, "music_tag");
//            FileUtil.readDirFilesExc(path, (filePath, file) -> {
//                System.out.println(filePath);
//                Music music = new Music();
//                String newName = UUID.randomUUID() + FileUtil.getFileSuffix(filePath);
//                music.setName(file.getName());
//                music.setUrl("/music/" + newName);
//                music.setRealPath(musicPath + newName);
//                music.setCreateTime(new Date());
//                music.setTagId(tagId);
//                music.setSuffix(FileUtil.getFileSuffix(filePath));
//                JdbcHelper.insert(music, "music");
//                FileUtil.copyFile(filePath, musicPath + newName,false);
//            });
////            JdbcHelper.insertWithReturnPrimeKey("insert into music_tag(tag_name) values(?)", "test");
////            System.out.println(musicTag.getId());
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        } finally {
//            JdbcHelper.free();
//        }
    }
}
