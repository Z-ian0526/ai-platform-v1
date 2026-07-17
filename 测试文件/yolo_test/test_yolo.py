"""
YOLOv8 测试脚本
功能：使用 YOLOv8 预训练模型进行目标检测
用法：python test_yolo.py [图片路径]
"""

import sys
import os
from ultralytics import YOLO

def main():
    # 设置模型存放目录（当前脚本所在目录）
    script_dir = os.path.dirname(os.path.abspath(__file__))
    model_dir = os.path.join(script_dir, "models")
    os.makedirs(model_dir, exist_ok=True)

    # 1. 加载预训练模型（首次运行会自动下载 yolov8n.pt）
    print("正在加载 YOLOv8n 模型...")
    model = YOLO("yolov8n.pt")  # n=nano, s=small, m=medium, l=large, x=xlarge
    print(f"模型加载完成，存放路径: {os.path.abspath('yolov8n.pt')}")

    # 2. 检测图片
    if len(sys.argv) > 1:
        image_path = sys.argv[1]
    else:
        # 如果没有传图片路径，使用 ultralytics 自带的测试图片
        from ultralytics import ASSETS
        image_path = os.path.join(ASSETS, "bus.jpg")
        print(f"未指定图片，使用默认测试图片: {image_path}")

    print(f"正在对图片进行检测: {image_path}")
    results = model(image_path)

    # 3. 显示检测结果
    for r in results:
        print(f"\n=== 检测结果 ===")
        print(f"检测到 {len(r.boxes)} 个目标:")
        for i, box in enumerate(r.boxes):
            cls_id = int(box.cls[0])
            cls_name = model.names[cls_id]
            conf = float(box.conf[0])
            x1, y1, x2, y2 = box.xyxy[0].tolist()
            print(f"  {i+1}. {cls_name} (置信度: {conf:.2f}) 坐标: ({x1:.0f}, {y1:.0f}, {x2:.0f}, {y2:.0f})")

        # 4. 保存结果图片
        output_dir = os.path.join(script_dir, "output")
        os.makedirs(output_dir, exist_ok=True)
        output_path = os.path.join(output_dir, "result.jpg")
        r.save(output_path)
        print(f"\n结果图片已保存到: {output_path}")

    print("\n✅ YOLOv8 测试完成！")

if __name__ == "__main__":
    main()
