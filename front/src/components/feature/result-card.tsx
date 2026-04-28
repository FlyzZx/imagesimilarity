import {SearchResult} from "@/types/search";
import {Card, CardDescription, CardHeader, CardTitle} from "@/components/ui/card";
import {Field, FieldLabel} from "@/components/ui/field";
import {Progress} from "@/components/ui/progress";
import {useEffect, useState} from "react";

type ResultCardProps = {
  result: SearchResult;
}

const getScoreColors = (percentage: number) => {
  if (percentage >= 85) {
    return {
      progressColor: "[&>div]:bg-green-500",
      textColor: "text-green-500",
    };
  }

  if (percentage >= 65) {
    return {
      progressColor: "[&>div]:bg-orange-400",
      textColor: "text-orange-400",
    };
  }

  return {
    progressColor: "[&>div]:bg-red-500",
    textColor: "text-red-500",
  };
};

export const ResultCard = ({result}: ResultCardProps) => {
  const percentage = Number.parseFloat(result.score.toFixed(2));
  const {progressColor, textColor} = getScoreColors(percentage);
  const [progress, setProgress] = useState(0);

  useEffect(() => {
    const timer = setTimeout(() => setProgress(percentage), 200);
    return () => clearTimeout(timer);
  }, [percentage]);

  return (
    <Card className="relative w-full max-w-sm pt-0">
      <img
        src={`/api/images/${result.uuid}`}
        alt={`Result with score ${progress}`}
        className="relative z-20 w-full aspect-video object-scale-down"
      />
      <CardHeader>
        <CardTitle>Pertinence</CardTitle>
        <CardDescription>
          <Field className="w-full max-w-sm">
            <FieldLabel htmlFor="progress-upload" className={`${textColor}`}>
              <span>Score</span>
              <span className="ml-auto">{`${progress}%`}</span>
            </FieldLabel>
            <Progress value={progress} className={`${progressColor}`}/>
          </Field>
        </CardDescription>
      </CardHeader>
    </Card>
  )
}